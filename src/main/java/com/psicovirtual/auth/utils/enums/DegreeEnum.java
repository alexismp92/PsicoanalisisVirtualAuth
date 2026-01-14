package com.psicovirtual.auth.utils.enums;

public enum DegreeEnum {
    DOCTORATE("DOCTORATE"),
    MASTER("MASTER"),
    BACHELOR("BACHELOR");

    private final String id;

    DegreeEnum(String id) {
        this.id = id;
    }

    public static DegreeEnum fromId(String id) {
        for (DegreeEnum degree : values()) {
            if (degree.id.equalsIgnoreCase(id)) {
                return degree;
            }
        }
        throw new IllegalArgumentException("No enum constant with id " + id);
    }
}
