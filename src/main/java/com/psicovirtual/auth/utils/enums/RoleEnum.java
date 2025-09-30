package com.psicovirtual.auth.utils.enums;

public enum RoleEnum {
    ADMIN("ADMIN"),
    THERAPIST("THERAPIST"),
    USER("USER");

    private final String id;
    RoleEnum(String id) {
        this.id = id;
    }
}
