package com.company.hraccount.controller;

import com.company.hraccount.security.FullAccessRole;
import com.company.hraccount.security.resourse.*;
import io.jmix.core.security.CurrentAuthentication;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.company.hraccount.service.notification.NotificationService;
import com.company.hraccount.service.notification.NotificationService.RequestEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/rest/period-requests")
public class PeriodRequestController {
    private final NotificationService notifications;
    private final JdbcTemplate db;
    private final CurrentAuthentication auth;
    private static final String STAFF = """
            from hr_employee e left join hr_position p on p.id=e.position_id
            left join hr_department d on d.id=p.department_id
            left join hr_employee manager on manager.id=d.manager_id
            """;
    private static final String TARGET = "e.active=true and (e.username=? or (? and manager.username=?))";
    private static final String VISIBLE = "(? or r.submitted_by=? or e.username=? or (? and assigned.username=?))";
    private static final String REQUESTS = " from hr_period_request r join hr_employee e on e.id=r.employee_id left join hr_employee assigned on assigned.id=r.manager_id ";

    public PeriodRequestController(JdbcTemplate db, CurrentAuthentication auth, NotificationService notifications) {
        this.notifications = notifications;
        this.db = db;
        this.auth = auth;
    }

    private String login() { return auth.getUser().getUsername(); }
    private boolean role(String code) {
        return auth.getUser().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_"+code));
    }
    private boolean reviewer() { return role(HrAdminResourceRole.CODE) || role(FullAccessRole.CODE); }
    private boolean manager() { return role(ManagerResourceRole.CODE); }
    private boolean canSubmit(String kind) {
        return manager() || role(EmployeeResourceRole.CODE);
    }
    private void checkKind(String kind) {
        if (!Set.of("absence","sickLeave").contains(kind)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }
    private void require(boolean allowed) {
        if (!allowed) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @GetMapping("/{kind}/targets")
    public List<Map<String,Object>> targets(@PathVariable("kind") String kind) {
        checkKind(kind);
        require(canSubmit(kind));
        return db.queryForList("select e.id, concat_ws(' ',e.last_name,e.first_name) as name "+STAFF+
                " where "+TARGET+" order by name",login(),manager(),login());
    }

    @PostMapping("/{kind}")
    @Transactional(rollbackFor=Exception.class)
    public void submit(@PathVariable("kind") String kind, @RequestParam("employeeId") UUID employee,
                       @RequestParam("startDate") LocalDate start, @RequestParam(value="endDate",required=false) LocalDate end,
                       @RequestParam(value="description",defaultValue="") String description,
                       @RequestParam("documents") List<MultipartFile> documents) throws IOException {
        checkKind(kind);
        require(canSubmit(kind));
        if ((end==null && kind.equals("absence")) || (end!=null && end.isBefore(start)) ||
                description.length() > 1000 || documents.isEmpty() || documents.stream().anyMatch(MultipartFile::isEmpty))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Проверьте даты и приложите документы");
        UUID id = UUID.randomUUID();
        int count = db.update("insert into hr_period_request(id,kind,employee_id,submitted_by,start_date,end_date,description,manager_id) "+
                "select ?,?,e.id,?,?,?,?,case when ? then null else manager.id end "+STAFF+" where e.id=? and "+TARGET,
                id,kind,login(),start,end,description,manager(),employee,login(),manager(),login());
        require(count==1);
        if (!manager() && Boolean.FALSE.equals(db.queryForObject(
                "select manager_id is not null and manager_id<>employee_id from hr_period_request where id=?", Boolean.class,id))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Для сотрудника не назначен руководитель");
        }
        if (manager()) {
            notifyRequest(id, RequestEvent.MANAGER_SUBMITTED);
            notifyRequest(id, RequestEvent.HR_REVIEW);
        } else {
            notifyRequest(id, RequestEvent.MANAGER_REVIEW);
        }
        for (MultipartFile file:documents) {
            db.update("insert into hr_request_document(id,request_id,filename,content) values(?,?,?,?)",
                    UUID.randomUUID(),id,Objects.requireNonNullElse(file.getOriginalFilename(),"document"),file.getBytes());
        }
    }

    private void notifyRequest(UUID id, RequestEvent event) {
        db.query("select r.employee_id,r.manager_id,d.organization_id,r.start_date,r.kind from hr_period_request r " +
                "join hr_employee e on e.id=r.employee_id join hr_position p on p.id=e.position_id " +
                "join hr_department d on d.id=p.department_id where r.id=?", rs -> {
                    if (!rs.next()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Не найдено подразделение сотрудника");
                    notifications.requestEvent(id,rs.getObject(1,UUID.class),rs.getObject(2,UUID.class),
                            rs.getObject(3,UUID.class),rs.getDate(4).toLocalDate(),rs.getString(5),event);
                    return true;
                }, id);
    }

    @GetMapping("/{kind}")
    public List<Map<String,Object>> list(@PathVariable("kind") String kind) {
        checkKind(kind);
        require(reviewer() || canSubmit(kind));
        return db.queryForList("select (r.manager_id is not null and r.manager_reviewed_at is null) as manager_stage, (? and assigned.username=?) as my_review,r.id,r.start_date,r.end_date,r.decision,r.description,"+
                "concat_ws(' ',e.last_name,e.first_name) as employee"+REQUESTS+
                "where r.kind=? and "+VISIBLE+" order by r.created_at desc",manager(),login(),kind,reviewer(),login(),login(),manager(),login());
    }

    @GetMapping("/{id}/documents")
    public List<Map<String,Object>> documents(@PathVariable("id") UUID id) {
        return db.queryForList("select f.id,f.filename"+REQUESTS+
                "join hr_request_document f on f.request_id=r.id where r.id=? and "+VISIBLE,id,reviewer(),login(),login(),manager(),login());
    }

    @GetMapping("/documents/{id}/content")
    public ResponseEntity<byte[]> download(@PathVariable("id") UUID id) {
        return db.query("select f.filename,f.content"+REQUESTS+
                "join hr_request_document f on f.request_id=r.id where f.id=? and "+VISIBLE, rs -> {
                    if (!rs.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                    String disposition = ContentDisposition.attachment().filename(rs.getString(1),StandardCharsets.UTF_8).build().toString();
                    return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                            .header(HttpHeaders.CONTENT_DISPOSITION,disposition).body(rs.getBytes(2));
                },id,reviewer(),login(),login(),manager(),login());
    }

    @PostMapping("/{id}/manager-decision/{decision}")
    @Transactional
    public void managerDecision(@PathVariable("id") UUID id,@PathVariable("decision") String decision) {
        require(manager());
        if (!Set.of("approved","rejected").contains(decision)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        int changed = db.update("update hr_period_request r set manager_reviewed_at=now(), decision=? "+
                "from hr_employee m where r.id=? and r.manager_id=m.id and m.username=? "+
                "and r.decision='pending' and r.manager_reviewed_at is null",
                decision.equals("approved") ? "pending" : "rejected",id,login());
        if (changed!=1) throw new ResponseStatusException(HttpStatus.CONFLICT,"Заявка недоступна для согласования");
        notifyRequest(id, decision.equals("approved") ? RequestEvent.HR_REVIEW : RequestEvent.REJECTED);
    }

    @PostMapping("/{id}/decision/{decision}")
    @Transactional
    public void decide(@PathVariable("id") UUID id,@PathVariable("decision") String decision) {
        require(reviewer());
        if (!Set.of("approved","rejected").contains(decision)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        int changed = db.update("update hr_period_request set decision=?,reviewed_by=?,reviewed_at=now() where id=? and decision='pending' and (manager_id is null or manager_reviewed_at is not null)",
                decision,login(),id);
        if (changed!=1) throw new ResponseStatusException(HttpStatus.CONFLICT,"Заявка уже обработана или отсутствует");
        notifyRequest(id, decision.equals("approved") ? RequestEvent.APPROVED : RequestEvent.REJECTED);
        if (decision.equals("rejected")) return;
        String kind = db.queryForObject("select kind from hr_period_request where id=?",String.class,id);
        boolean absence = "absence".equals(kind);
        String table = absence ? "hr_absence" : "hr_sick_leave";
        String note = absence ? ",description" : "";
        db.update("insert into "+table+"(id,version,created_by,created_date,rejected,employee_id,start_date,end_date"+note+") "+
                "select id,1,?,now(),false,employee_id,start_date,end_date"+note+" from hr_period_request where id=?",login(),id);
    }
}
