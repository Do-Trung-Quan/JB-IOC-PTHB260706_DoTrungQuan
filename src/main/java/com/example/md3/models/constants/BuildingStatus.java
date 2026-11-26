package com.example.md3.models.constants;

public final class BuildingStatus {
    private BuildingStatus() {
    }

    public static final short CANCELLED = 0;
    public static final short IN_PROGRESS = 1;
    public static final short COMPLETED = 2;

    public static boolean isValid(Short status) {
        return status != null && status >= CANCELLED && status <= COMPLETED;
    }
}
