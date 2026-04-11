package com.base.constant.car;

public enum CarFuelType {
    GASOLINE(0),
    DIESEL(1),
    ELECTRIC(2),
    HYBRID(3);

    private final int value;

    CarFuelType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static CarFuelType fromValue(int value) {
        for (CarFuelType type : CarFuelType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid fuel type value: " + value);
    }
}
