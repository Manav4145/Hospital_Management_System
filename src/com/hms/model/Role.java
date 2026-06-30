package com.hms.model;

public enum Role {
    ADMIN, DOCTOR, RECEPTIONIST;

    public static Role fromString(String roleStr) {
        if (roleStr == null) return null;
        for (Role r : Role.values()) {
            if (r.name().equalsIgnoreCase(roleStr)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + roleStr);
    }
}
