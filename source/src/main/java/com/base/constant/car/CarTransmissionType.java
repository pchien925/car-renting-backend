package com.base.constant.car;

public enum CarTransmissionType {
    MANUAL(1),
    AUTOMATIC(2);

    private final int value;

    CarTransmissionType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static CarTransmissionType fromValue(int value) {
        for (CarTransmissionType type : CarTransmissionType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid transmission type value: " + value);
    }
}
