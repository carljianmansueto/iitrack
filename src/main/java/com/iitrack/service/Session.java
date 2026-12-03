package com.iitrack.service;

import java.time.LocalDate;

/** Holds the logged-in user. Replace with real auth/database later. */
public final class Session {
    public static String displayName = "";
    public static String email = "";
    public static LocalDate joined = LocalDate.now();
    public static int claims = 0;

    private Session() {}

    public static String firstName() {
        if (displayName == null || displayName.isBlank()) return "there";
        return displayName.trim().split("\\s+")[0];
    }

    public static void clear() {
        displayName = "";
        email = "";
        claims = 0;
    }
}
