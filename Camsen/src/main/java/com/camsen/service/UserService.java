package com.camsen.service;

import com.camsen.model.AdminUser;
import com.camsen.model.CaregiverUser;
import com.camsen.model.Role;
import com.camsen.model.User;
import com.camsen.model.UserStatus;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Optional;

/** In-memory account repository with the demo team from the design. */
public class UserService {
    private final ObservableList<User> users = FXCollections.observableArrayList();
    private int sequence;

    public UserService() {
        seedDemoTeam();
    }

    private void seedDemoTeam() {
        users.add(new AdminUser("u1", "Soun Puthimonouk", "admin@camsen.app", "admin123"));

        CaregiverUser sokDara = new CaregiverUser(
                "u2", "Sok Dara", "sok.dara@camsen.app", "care123");
        sokDara.setStatus(UserStatus.ACTIVE);
        users.add(sokDara);

        CaregiverUser invited = new CaregiverUser(
                "u3", "Chan Vann Sophea", "chan.vann@camsen.app",
                null, UserStatus.INVITED);
        users.add(invited);

        sequence = 3;
    }

    public ObservableList<User> getUsers() {
        return users;
    }

    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        String normalized = email.trim().toLowerCase();
        return users.stream()
                .filter(user -> user.getEmail().equals(normalized))
                .findFirst();
    }

    public boolean emailExists(String email, String exceptUserId) {
        if (email == null) {
            return false;
        }
        String normalized = email.trim().toLowerCase();
        return users.stream().anyMatch(user -> user.getEmail().equals(normalized)
                && !user.getId().equals(exceptUserId));
    }

    public User invite(String fullName, String email, Role role) {
        String id = "u" + (++sequence);
        User user = switch (role) {
            case ADMIN -> new AdminUser(id, fullName, email, null, UserStatus.INVITED);
            case CAREGIVER -> new CaregiverUser(id, fullName, email, null, UserStatus.INVITED);
        };
        users.add(user);
        return user;
    }

    public void remove(User user) {
        users.remove(user);
    }

    public void grantAllRooms(Iterable<String> roomIds) {
        for (User user : users) {
            if (user.getStatus() != UserStatus.INVITED) {
                user.grantAllRooms(java.util.stream.StreamSupport
                        .stream(roomIds.spliterator(), false).toList());
            }
        }
    }
}
