package com.mhcpms.service;

import com.mhcpms.model.Role;
import com.mhcpms.model.User;

import java.util.Optional;

public interface Authenticatable {
    Optional<User> authenticate(String email, String password, Role expectedRole);

    User getAuthenticatedUser();

    Role getCurrentRole();

    void logout();
}
