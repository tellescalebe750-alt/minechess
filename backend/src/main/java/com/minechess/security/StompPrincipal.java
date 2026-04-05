package com.minechess.security;

import java.security.Principal;

public class StompPrincipal implements Principal {

    private final Long userId;
    private final String email;

    public StompPrincipal(Long userId, String email) {
        this.userId = userId;
        this.email = email;
    }

    @Override
    public String getName() {
        return String.valueOf(userId);
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }
}
