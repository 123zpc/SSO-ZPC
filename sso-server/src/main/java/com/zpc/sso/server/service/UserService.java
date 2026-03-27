package com.zpc.sso.server.service;

import com.zpc.sso.server.domain.SsoUser;
import com.zpc.sso.server.repository.SsoUserRepository;
import java.time.Instant;
import java.util.LinkedHashSet;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final SsoUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(SsoUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserProfile register(RegistrationCommand command) {
        String username = normalize(command.username());
        String email = normalize(command.email());
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        SsoUser user = new SsoUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setDisplayName(defaultIfBlank(command.displayName(), username));
        user.setTenantCode(defaultIfBlank(command.tenantCode(), "default"));
        user.setPasswordHash(passwordEncoder.encode(command.password()));
        user.setRoles(new LinkedHashSet<>());
        user.getRoles().add("ROLE_USER");
        SsoUser saved = userRepository.save(user);
        return toProfile(saved);
    }

    @Transactional(readOnly = true)
    public SsoUser getRequiredByUsername(String username) {
        return userRepository.findByUsername(normalize(username))
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Transactional(readOnly = true)
    public SsoUser getRequiredById(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Transactional
    public void markLoginSuccess(String username) {
        SsoUser user = getRequiredByUsername(username);
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public UserProfile getProfileByUsername(String username) {
        return toProfile(getRequiredByUsername(username));
    }

    public UserProfile toProfile(SsoUser user) {
        return new UserProfile(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.getTenantCode(),
                user.getRoles(),
                user.getCreatedAt(),
                user.getLastLoginAt());
    }

    private String normalize(String value) {
        return defaultIfBlank(value, "").toLowerCase();
    }

    private String defaultIfBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    public record RegistrationCommand(String username, String email, String password, String displayName, String tenantCode) {
    }

    public record UserProfile(String id, String username, String email, String displayName, String tenantCode,
                              java.util.Set<String> roles, Instant createdAt, Instant lastLoginAt) {
    }
}
