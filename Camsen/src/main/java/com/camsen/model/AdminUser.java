package com.camsen.model;

/** Administrator account: can manage users and every room. */
public class AdminUser extends User {
    public AdminUser(String id, String fullName, String email, String rawPassword) {
        this(id, fullName, email, rawPassword, UserStatus.ACTIVE);
    }

    public AdminUser(String id, String fullName, String email,
                     String rawPassword, UserStatus status) {
        super(id, fullName, email, rawPassword, status, Permission.values());
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    @Override
    public boolean canManageUsers() {
        return true;
    }
}
