package com.zpc.sso.server.service;

import com.zpc.sso.server.config.SsoServerProperties;
import com.zpc.sso.server.domain.AuthorizationCodeRecord;
import com.zpc.sso.server.domain.RefreshTokenRecord;
import com.zpc.sso.server.domain.SsoClient;
import com.zpc.sso.server.domain.SsoUser;
import com.zpc.sso.server.repository.AuthorizationCodeRepository;
import com.zpc.sso.server.repository.RefreshTokenRepository;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class OAuthService {

    private final AuthorizationCodeRepository authorizationCodeRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserService userService;
    private final ClientService clientService;
    private final TokenService tokenService;
    private final AuditLogService auditLogService;
    private final SsoServerProperties properties;

    public OAuthService(AuthorizationCodeRepository authorizationCodeRepository,
                        RefreshTokenRepository refreshTokenRepository,
                        UserService userService,
                        ClientService clientService,
                        TokenService tokenService,
                        AuditLogService auditLogService,
                        SsoServerProperties properties) {
        this.authorizationCodeRepository = authorizationCodeRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userService = userService;
        this.clientService = clientService;
        this.tokenService = tokenService;
        this.auditLogService = auditLogService;
        this.properties = properties;
    }

    @Transactional
    public String createAuthorizationRedirect(String clientId, String redirectUri, String requestedScope,
                                              String state, SsoUser user, String sourceIp) {
        SsoClient client = clientService.findRequiredByClientId(clientId);
        clientService.ensureGrantTypeAllowed(client, "authorization_code");
        clientService.validateRedirectUri(client, redirectUri);
        Set<String> scopes = clientService.resolveScopes(client, requestedScope);

        AuthorizationCodeRecord record = new AuthorizationCodeRecord();
        record.setCode(tokenService.createAuthorizationCode());
        record.setClientId(client.getClientId());
        record.setUserId(user.getId());
        record.setRedirectUri(redirectUri);
        record.setScopes(scopes);
        record.setExpiresAt(Instant.now().plus(properties.getAuthCodeTtl()));
        record.setUsed(false);
        authorizationCodeRepository.save(record);

        auditLogService.log("AUTHORIZE_CODE_CREATED", user.getUsername(), clientId, sourceIp, String.join(" ", scopes));

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("code", record.getCode());
        if (state != null && !state.isBlank()) {
            builder.queryParam("state", state);
        }
        return builder.build(true).toUriString();
    }

    @Transactional
    public TokenService.IssuedTokens exchangeAuthorizationCode(String clientId, String clientSecret, String code,
                                                               String redirectUri, String sourceIp) {
        SsoClient client = clientService.authenticateClient(clientId, clientSecret);
        clientService.ensureGrantTypeAllowed(client, "authorization_code");
        AuthorizationCodeRecord record = authorizationCodeRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Authorization code not found"));
        if (record.isUsed() || record.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Authorization code is expired or already used");
        }
        if (!record.getClientId().equals(clientId)) {
            throw new IllegalArgumentException("Authorization code does not belong to this client");
        }
        if (!record.getRedirectUri().equals(redirectUri)) {
            throw new IllegalArgumentException("redirect_uri does not match");
        }

        SsoUser user = userService.getRequiredById(record.getUserId());
        TokenService.IssuedTokens tokens = tokenService.issueUserTokens(user, client, record.getScopes());

        RefreshTokenRecord refreshTokenRecord = new RefreshTokenRecord();
        refreshTokenRecord.setTokenId(tokens.refreshToken());
        refreshTokenRecord.setClientId(clientId);
        refreshTokenRecord.setUserId(user.getId());
        refreshTokenRecord.setScopes(record.getScopes());
        refreshTokenRecord.setExpiresAt(Instant.now().plus(properties.getRefreshTokenTtl()));
        refreshTokenRecord.setRevoked(false);
        refreshTokenRepository.save(refreshTokenRecord);

        record.setUsed(true);
        authorizationCodeRepository.save(record);
        auditLogService.log("TOKEN_ISSUED", user.getUsername(), clientId, sourceIp, "authorization_code");
        return tokens;
    }

    @Transactional
    public TokenService.IssuedTokens refreshTokens(String clientId, String clientSecret, String refreshToken, String sourceIp) {
        SsoClient client = clientService.authenticateClient(clientId, clientSecret);
        clientService.ensureGrantTypeAllowed(client, "refresh_token");
        RefreshTokenRecord record = refreshTokenRepository.findByTokenId(refreshToken)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token not found"));
        if (record.isRevoked() || record.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Refresh token is expired or revoked");
        }
        if (!record.getClientId().equals(clientId)) {
            throw new IllegalArgumentException("Refresh token does not belong to this client");
        }

        SsoUser user = userService.getRequiredById(record.getUserId());
        TokenService.IssuedTokens tokens = tokenService.issueUserTokens(user, client, record.getScopes());

        record.setRevoked(true);
        refreshTokenRepository.save(record);

        RefreshTokenRecord nextRecord = new RefreshTokenRecord();
        nextRecord.setTokenId(tokens.refreshToken());
        nextRecord.setClientId(clientId);
        nextRecord.setUserId(user.getId());
        nextRecord.setScopes(record.getScopes());
        nextRecord.setExpiresAt(Instant.now().plus(properties.getRefreshTokenTtl()));
        nextRecord.setRevoked(false);
        refreshTokenRepository.save(nextRecord);

        auditLogService.log("TOKEN_REFRESHED", user.getUsername(), clientId, sourceIp, "refresh_token");
        return tokens;
    }

    @Transactional
    public TokenService.IssuedTokens issueClientCredentials(String clientId, String clientSecret, String scope, String sourceIp) {
        SsoClient client = clientService.authenticateClient(clientId, clientSecret);
        clientService.ensureGrantTypeAllowed(client, "client_credentials");
        Set<String> scopes = clientService.resolveScopes(client, scope);
        auditLogService.log("CLIENT_CREDENTIALS_ISSUED", clientId, clientId, sourceIp, String.join(" ", scopes));
        return tokenService.issueClientCredentialsTokens(client, scopes);
    }

    @Transactional
    public Map<String, Object> introspect(String clientId, String clientSecret, String token, String sourceIp) {
        clientService.authenticateClient(clientId, clientSecret);
        Map<String, Object> result = new LinkedHashMap<>(tokenService.introspect(token));
        auditLogService.log("TOKEN_INTROSPECTED", clientId, clientId, sourceIp, "introspect");
        return result;
    }
}
