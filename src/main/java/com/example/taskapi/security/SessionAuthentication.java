package com.example.taskapi.security;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

public class SessionAuthentication extends AbstractAuthenticationToken {

    private final CurrentUser principal;

    public SessionAuthentication(CurrentUser principal) {
        super(List.of(new SimpleGrantedAuthority("ROLE_" + principal.getRole().name())));
        this.principal = principal;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return principal.getToken();
    }

    @Override
    public CurrentUser getPrincipal() {
        return principal;
    }
}
