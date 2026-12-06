package com.company.hraccount.entity.absence;

import io.jmix.core.metamodel.datatype.EnumClass;

import org.springframework.lang.Nullable;

public enum VacationType implements EnumClass<String> {

    PLANNED("planned");

    private final String id;

    VacationType(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    @Nullable
    public static VacationType fromId(String id) {
        for (VacationType at : VacationType.values()) {
            if (at.getId().equals(id)) {
                return at;
            }
        }
        return null;
    }
}
