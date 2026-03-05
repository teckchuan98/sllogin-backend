package com.example.taskapi.security;

import com.example.taskapi.enums.Role;

public class CurrentUser {

    private final Long id;
    private final String username;
    private final Role role;
    private final String token;

    public CurrentUser(Long id, String username, Role role, String token) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    public String getToken() {
        return token;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
