package com.psicovirtual.auth.utils.enums;

public enum PhoneTypeEnum {
    MOBILE("MOBILE"),
    HOME("HOME"),
    WORK("WORK");

    private final String id;

    PhoneTypeEnum(String id) {
        this.id = id;
    }

    public static PhoneTypeEnum fromId(String id) {
        for (PhoneTypeEnum phoneType : values()) {
            if (phoneType.id.equalsIgnoreCase(id)) {
                return phoneType;
            }
        }
        throw new IllegalArgumentException("No enum constant with id " + id);
    }
}
