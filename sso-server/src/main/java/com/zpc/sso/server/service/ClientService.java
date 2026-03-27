package com.zpc.sso.server.service;

import com.zpc.sso.server.domain.SsoClient;
import com.zpc.sso.server.repository.SsoClientRepository;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientService {

    private final SsoClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;

    public ClientService(SsoClientRepository clientRepository, PasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public SsoClient findRequiredByClientId(String clientId) {
        return clientRepository.findByClientId(clientId)
                .filter(SsoClient::isEnabled)
                .orElseThrow(() -> new IllegalArgumentException("Client not found or disabled"));
    }

    @Transactional(readOnly = true)
    public SsoClient authenticateClient(String clientId, String clientSecret) {
        SsoClient client = findRequiredByClientId(clientId);
        if (!passwordEncoder.matches(clientSecret, client.getClientSecretHash())) {
            throw new IllegalArgumentException("Invalid client secret");
        }
        return client;
    }

    public void validateRedirectUri(SsoClient client, String redirectUri) {
        if (!client.getRedirectUris().contains(redirectUri)) {
            throw new IllegalArgumentException("redirect_uri is not registered");
        }
    }

    public void ensureGrantTypeAllowed(SsoClient client, String grantType) {
        if (!client.getGrantTypes().contains(grantType)) {
            throw new IllegalArgumentException("Client does not allow grant_type=" + grantType);
        }
    }

    public Set<String> resolveScopes(SsoClient client, String requestedScope) {
        if (requestedScope == null || requestedScope.isBlank()) {
            return new LinkedHashSet<>(client.getScopes());
        }
        Set<String> requested = Arrays.stream(requestedScope.trim().split("\\s+"))
                .filter(value -> !value.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (!client.getScopes().containsAll(requested)) {
            throw new IllegalArgumentException("Requested scope is not allowed for this client");
        }
        return requested;
    }
}
