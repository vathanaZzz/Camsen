package com.camsen.model;

/** Caregiver account: monitors rooms but cannot manage the team. */
public class CaregiverUser extends User {
    public CaregiverUser(String id, String fullName, String email, String rawPassword) {
        this(id, fullName, email, rawPassword, UserStatus.ACTIVE);
    }

    public CaregiverUser(String id, String fullName, String email,
                         String rawPassword, UserStatus status) {
        super(id, fullName, email, rawPassword, status,
                Permission.LIVE_CAMERA, Permission.HEALTH_CHECK);
    }

    @Override
    public Role getRole() {
        return Role.CAREGIVER;
    }

    @Override
    public boolean canManageUsers() {
        return false;
    }
}
