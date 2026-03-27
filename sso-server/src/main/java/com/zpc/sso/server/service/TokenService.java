package com.zpc.sso.server.service;

import com.zpc.sso.server.config.SsoServerProperties;
import com.zpc.sso.server.domain.SsoClient;
import com.zpc.sso.server.domain.SsoUser;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;
    private final SigningKeyService.JwtKeyMaterial keyMaterial;
    private final SsoServerProperties properties;

    public TokenService(JwtEncoder jwtEncoder,
                        JwtDecoder jwtDecoder,
                        SigningKeyService.JwtKeyMaterial keyMaterial,
                        SsoServerProperties properties) {
        this.jwtEncoder = jwtEncoder;
        this.jwtDecoder = jwtDecoder;
        this.keyMaterial = keyMaterial;
        this.properties = properties;
    }

    public IssuedTokens issueUserTokens(SsoUser user, SsoClient client, Set<String> scopes) {
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plus(properties.getAccessTokenTtl());
        String scopeValue = String.join(" ", scopes);

        JwtClaimsSet accessClaims = JwtClaimsSet.builder()
                .issuer(properties.getResolvedIssuer())
                .subject(user.getId())
                .audience(List.of(client.getClientId()))
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("client_id", client.getClientId())
                .claim("username", user.getUsername())
                .claim("email", user.getEmail())
                .claim("display_name", user.getDisplayName())
                .claim("tenant", user.getTenantCode())
                .claim("roles", user.getRoles())
                .claim("scope", scopeValue)
                .claim("token_type", "access_token")
                .build();

        JwtClaimsSet idClaims = JwtClaimsSet.builder()
                .issuer(properties.getResolvedIssuer())
                .subject(user.getId())
                .audience(List.of(client.getClientId()))
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("username", user.getUsername())
                .claim("email", user.getEmail())
                .claim("display_name", user.getDisplayName())
                .claim("tenant", user.getTenantCode())
                .claim("roles", user.getRoles())
                .claim("token_type", "id_token")
                .build();

        return new IssuedTokens(
                encode(accessClaims),
                encode(idClaims),
                createOpaqueToken(),
                properties.getAccessTokenTtl().toSeconds(),
                scopes,
                expiresAt);
    }

    public IssuedTokens issueClientCredentialsTokens(SsoClient client, Set<String> scopes) {
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plus(properties.getAccessTokenTtl());
        JwtClaimsSet accessClaims = JwtClaimsSet.builder()
                .issuer(properties.getResolvedIssuer())
                .subject("service:" + client.getClientId())
                .audience(List.of(client.getClientId()))
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("client_id", client.getClientId())
                .claim("roles", List.of("ROLE_SERVICE"))
                .claim("scope", String.join(" ", scopes))
                .claim("token_type", "access_token")
                .build();
        return new IssuedTokens(encode(accessClaims), null, null, properties.getAccessTokenTtl().toSeconds(), scopes, expiresAt);
    }

    public Jwt decode(String token) {
        return jwtDecoder.decode(token);
    }

    public String createAuthorizationCode() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public String createOpaqueToken() {
        return UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
    }

    public String getPublicKeyPem() {
        return keyMaterial.publicKeyPem();
    }

    public Map<String, Object> introspect(String token) {
        Jwt jwt = decode(token);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("active", true);
        result.put("sub", jwt.getSubject());
        result.put("exp", jwt.getExpiresAt() == null ? null : jwt.getExpiresAt().getEpochSecond());
        result.put("iat", jwt.getIssuedAt() == null ? null : jwt.getIssuedAt().getEpochSecond());
        result.put("claims", jwt.getClaims());
        return result;
    }

    private String encode(JwtClaimsSet claimsSet) {
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256)
                .keyId(keyMaterial.keyId())
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claimsSet)).getTokenValue();
    }

    public record IssuedTokens(String accessToken, String idToken, String refreshToken, long expiresIn,
                               Set<String> scopes, Instant expiresAt) {
    }
}
