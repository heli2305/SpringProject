package com.example.demo.util;

public final class Constant {

    private Constant() {
    }

    public static final String SESSION_ACCOUNT = "account";
    public static final String SESSION_PENDING_EMAIL = "pendingEmail";
    public static final String SESSION_SUCCESS = "successMessage";
    public static final String SESSION_ALERT = "alertMessage";

    public static final String COOKIE_REMEMBER = "username";
    public static final int COOKIE_REMEMBER_MAX_AGE = 30 * 60;

    public static final int ROLE_ADMIN = 1;
    public static final int ROLE_MANAGER = 2;
    public static final int ROLE_USER = 5;
}
