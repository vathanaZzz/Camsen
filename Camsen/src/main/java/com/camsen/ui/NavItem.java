package com.camsen.ui;

/** Sidebar destinations. */
public enum NavItem {
    DASHBOARD("Dashboard", "dashboard", false),
    USERS("User Management", "users", true),
    ACTIVITY("Activity Log", "activity", false),
    SETTINGS("Settings", "settings", false);

    private final String label;
    private final String icon;
    private final boolean adminOnly;

    NavItem(String label, String icon, boolean adminOnly) {
        this.label = label;
        this.icon = icon;
        this.adminOnly = adminOnly;
    }

    public String getLabel() {
        return label;
    }

    public String getIcon() {
        return icon;
    }

    public boolean isAdminOnly() {
        return adminOnly;
    }
}
