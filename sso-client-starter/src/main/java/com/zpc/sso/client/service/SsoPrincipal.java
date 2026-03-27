package com.zpc.sso.client.service;

import java.io.Serializable;
import java.security.Principal;
import java.util.List;
import java.util.Map;

public class SsoPrincipal implements Principal, Serializable {

    private final String subject;
    private final String username;
    private final String email;
    private final String tenant;
    private final List<String> roles;
    private final Map<String, Object> claims;

    public SsoPrincipal(String subject, String username, String email, String tenant, List<String> roles, Map<String, Object> claims) {
        this.subject = subject;
        this.username = username;
        this.email = email;
        this.tenant = tenant;
        this.roles = roles;
        this.claims = claims;
    }

    @Override
    public String getName() {
        return username == null || username.isBlank() ? subject : username;
    }

    public String getSubject() {
        return subject;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getTenant() {
        return tenant;
    }

    public List<String> getRoles() {
        return roles;
    }

    public Map<String, Object> getClaims() {
        return claims;
    }
}
