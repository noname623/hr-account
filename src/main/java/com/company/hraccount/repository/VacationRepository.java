package com.company.hraccount.repository;

import com.company.hraccount.entity.absence.Vacation;
import io.jmix.core.FetchPlan;
import io.jmix.core.repository.JmixDataRepository;
import io.jmix.core.repository.Query;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VacationRepository extends JmixDataRepository<Vacation, UUID> {
    @Query("""
            select v from hr_Vacation v
            left join v.employee.position.department.manager m
            where v.id = :id
              and (:hr = true or v.employee.username = :username or (:manager = true and m.username = :username))
            """)
    Optional<Vacation> findDocumentSourceById(@Param("id") UUID id, @Param("username") String username,
                                              @Param("hr") boolean hr, @Param("manager") boolean manager,
                                              FetchPlan fetchPlan);

    @Query("select v from hr_Vacation v where v.rejected = false and v.startDate >= :fromDate and v.startDate <= :toDate")
    List<Vacation> findByStartDateBetween(@Param("fromDate") LocalDate from, @Param("toDate") LocalDate to,
                                          FetchPlan fetchPlan);

    default Optional<Vacation> findForHrApprovalById(UUID id) {
        return getDataManager().unconstrained().load(Vacation.class).id(id)
                .fetchPlan(plan -> plan.addFetchPlan(FetchPlan.LOCAL).add("employee", FetchPlan.LOCAL))
                .lockMode(LockModeType.PESSIMISTIC_WRITE).optional();
    }

    default void saveHrApproval(Vacation vacation) {
        getDataManager().unconstrained().save(vacation);
    }
}
