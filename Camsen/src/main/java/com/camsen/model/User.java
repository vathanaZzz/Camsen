package com.camsen.model;

import com.camsen.util.PasswordHasher;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableSet;

import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Abstract base class for every account.
 *
 * <p>Encapsulation: all mutable state is private and exposed through JavaFX
 * properties, so views observe the model instead of holding copies.</p>
 *
 * <p>Polymorphism: subclasses decide which role they are and whether they may
 * manage other users.</p>
 */
public abstract class User {
    private final String id;
    private final StringProperty fullName;
    private final String email;
    private final String passwordHash;
    private final ObjectProperty<UserStatus> status;
    private final Map<Permission, BooleanProperty> permissions = new EnumMap<>(Permission.class);
    private final ObservableSet<String> roomAccess =
            FXCollections.observableSet(new LinkedHashSet<>());

    protected User(String id, String fullName, String email, String rawPassword,
                   UserStatus status, Permission... granted) {
        this.id = id;
        this.fullName = new SimpleStringProperty(fullName);
        this.email = email == null ? "" : email.trim().toLowerCase();
        this.passwordHash = rawPassword == null || rawPassword.isBlank()
                ? null : PasswordHasher.hash(rawPassword);
        this.status = new SimpleObjectProperty<>(status);

        Set<Permission> grantedSet = Set.of(granted);
        for (Permission permission : Permission.values()) {
            permissions.put(permission,
                    new SimpleBooleanProperty(grantedSet.contains(permission)));
        }
    }

    public String getId() {
        return id;
    }

    public StringProperty fullNameProperty() {
        return fullName;
    }

    public String getFullName() {
        return fullName.get();
    }

    public void setFullName(String value) {
        fullName.set(value == null ? "" : value.trim());
    }

    public String getEmail() {
        return email;
    }

    public ObjectProperty<UserStatus> statusProperty() {
        return status;
    }

    public UserStatus getStatus() {
        return status.get();
    }

    public void setStatus(UserStatus value) {
        status.set(value);
    }

    public BooleanProperty permissionProperty(Permission permission) {
        return permissions.get(permission);
    }

    public boolean hasPermission(Permission permission) {
        return permissions.get(permission).get();
    }

    public void setPermission(Permission permission, boolean granted) {
        permissions.get(permission).set(granted);
    }

    public ObservableSet<String> roomAccess() {
        return roomAccess;
    }

    public boolean hasRoomAccess(String roomId) {
        return roomAccess.contains(roomId);
    }

    public void setRoomAccess(String roomId, boolean granted) {
        if (granted) {
            roomAccess.add(roomId);
        } else {
            roomAccess.remove(roomId);
        }
    }

    public void grantAllRooms(Collection<String> roomIds) {
        roomAccess.addAll(roomIds);
    }

    public boolean hasPassword() {
        return passwordHash != null;
    }

    public boolean checkPassword(String rawPassword) {
        return passwordHash != null && rawPassword != null
                && passwordHash.equals(PasswordHasher.hash(rawPassword));
    }

    public String getInitials() {
        String name = getFullName().trim();
        if (name.isEmpty()) {
            return "?";
        }
        String[] parts = name.split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].charAt(0) + "" + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    public String getFirstName() {
        String name = getFullName().trim();
        int space = name.indexOf(' ');
        return space < 0 ? name : name.substring(0, space);
    }

    /** Each subclass decides its own role (polymorphism). */
    public abstract Role getRole();

    /** Only administrators may open user management. */
    public abstract boolean canManageUsers();

    public boolean canControlDevices() {
        return hasPermission(Permission.LIVE_CAMERA);
    }

    @Override
    public String toString() {
        return getFullName() + " <" + email + "> [" + getRole().getLabel() + "]";
    }
}
