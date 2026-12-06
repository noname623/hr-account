package com.company.hraccount.controller;

import com.company.hraccount.service.VacationHrApprovalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/rest/vacations")
public class VacationHrApprovalController {
    private final VacationHrApprovalService approval;

    public VacationHrApprovalController(VacationHrApprovalService approval) {
        this.approval = approval;
    }

    @PutMapping("/{vacationId}/order/details")
    public ResponseEntity<Void> saveOrderDetails(@PathVariable("vacationId") UUID vacationId,
                                                  @RequestBody OrderDetails details) {
        approval.saveOrderDetails(vacationId, details.orderNumber(), details.orderDate());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{vacationId}/order/hr-sign")
    public ResponseEntity<Void> signOrder(@PathVariable("vacationId") UUID vacationId) {
        approval.signOrder(vacationId);
        return ResponseEntity.noContent().build();
    }

    public record OrderDetails(String orderNumber, LocalDate orderDate) {
    }
}
