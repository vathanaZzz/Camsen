package com.camsen.service;

import com.camsen.model.User;

/** Dependency inversion: views depend on this contract, not a database. */
public interface AuthService {
    User authenticate(String email, String password) throws AuthenticationException;
}
