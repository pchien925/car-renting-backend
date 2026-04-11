package com.base.constant.car;

public enum CarDocumentType {
    REGISTRATION(0),
    INSPECTION(1);

    private final int value;

    CarDocumentType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static CarDocumentType fromValue(int value) {
        for (CarDocumentType type : CarDocumentType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid car document type: " + value);
    }
}
