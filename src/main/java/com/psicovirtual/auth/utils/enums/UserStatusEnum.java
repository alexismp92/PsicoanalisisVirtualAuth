package com.psicovirtual.auth.utils.enums;

public enum UserStatusEnum {
    ACTIVE("ACTIVE"),
    INACTIVE("INACTIVE"),
    PENDING("PENDING"),
    LOCKED("LOCKED"),
    BANNED("BANNED");

    private final String id;

    UserStatusEnum(String id) {
        this.id = id;
    }

    public static UserStatusEnum fromId(String id) {
        for (UserStatusEnum type : values()) {
            if (type.id.equalsIgnoreCase(id)) {
                return type;
            }
        }
        throw new IllegalArgumentException("No enum constant with id " + id);
    }

}
