package com.enterprise.audit.context;

/** Holds the username associated with the current operation/thread. */
public final class AuditContext {
    private static final String DEFAULT_USER = "SYSTEM";
    private static final ThreadLocal<String> CURRENT_USER = new ThreadLocal<>();

    private AuditContext() { }

    public static void setCurrentUser(String username) {
        if (username == null || username.isBlank()) {
            CURRENT_USER.set(DEFAULT_USER);
        } else {
            CURRENT_USER.set(username.trim());
        }
    }

    public static String getCurrentUser() {
        String username = CURRENT_USER.get();
        return username == null ? DEFAULT_USER : username;
    }

    /** Always call this in a finally block when an operation is finished. */
    public static void clear() {
        CURRENT_USER.remove();
    }
}
