package com.company.hraccount.security;

import io.jmix.core.AccessManager;
import io.jmix.core.accesscontext.SpecificOperationAccessContext;
import io.jmix.core.security.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
public class PeriodWriteAccess {
    public static final String VACATIONS = "hr.vacations.write";
    public static final String ABSENCES = "hr.absences.write";

    private final AccessManager accessManager;

    public PeriodWriteAccess(AccessManager accessManager) {
        this.accessManager = accessManager;
    }

    public void checkNonVacationCreate() {
        SpecificOperationAccessContext hr = new SpecificOperationAccessContext(VACATIONS);
        accessManager.applyRegisteredConstraints(hr);
        if (!hr.isPermitted()) check(ABSENCES);
    }

    public void check(String operation) {
        SpecificOperationAccessContext context = new SpecificOperationAccessContext(operation);
        accessManager.applyRegisteredConstraints(context);
        if (!context.isPermitted()) {
            throw new AccessDeniedException("specific", operation);
        }
    }
}
