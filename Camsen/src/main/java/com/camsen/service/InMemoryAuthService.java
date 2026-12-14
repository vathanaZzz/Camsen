package com.camsen.service;

import com.camsen.model.User;
import com.camsen.model.UserStatus;

/** Demo authentication backed by {@link UserService}. */
public class InMemoryAuthService implements AuthService {
    private final UserService userService;

    public InMemoryAuthService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public User authenticate(String email, String password) throws AuthenticationException {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            throw new AuthenticationException("Please enter your email and password.");
        }
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new AuthenticationException("Invalid email or password."));
        if (user.getStatus() == UserStatus.INVITED) {
            throw new AuthenticationException("This invitation has not been accepted yet.");
        }
        if (!user.checkPassword(password)) {
            throw new AuthenticationException("Invalid email or password.");
        }
        user.setStatus(UserStatus.ACTIVE);
        return user;
    }
}
