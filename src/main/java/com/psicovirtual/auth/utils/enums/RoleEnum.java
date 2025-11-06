package com.psicovirtual.auth.utils.enums;

public enum RoleEnum {
    ADMIN("ADMIN"),
    THERAPIST("THERAPIST"),
    USER("USER");

    private final String id;
    RoleEnum(String id) {
        this.id = id;
    }

    public static RoleEnum fromId(String id) {
        for (RoleEnum role : values()) {
            if (role.id.equalsIgnoreCase(id)) {
                return role;
            }
        }
        throw new IllegalArgumentException("No enum constant with id " + id);
    }

}
