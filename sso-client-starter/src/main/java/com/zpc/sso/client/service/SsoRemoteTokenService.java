package com.zpc.sso.client.service;

import com.zpc.sso.client.properties.SsoClientProperties;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Service
public class SsoRemoteTokenService {

    public static final String SESSION_TOKEN_KEY = "SSO_TOKEN_BUNDLE";
    private static final String SESSION_STATE_PREFIX = "SSO_STATE_";

    private final RestClient restClient;
    private final SsoClientProperties properties;
    private volatile JwtDecoder jwtDecoder;

    public SsoRemoteTokenService(RestClient restClient, SsoClientProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    public SsoTokenBundle exchangeCode(String code) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("code", code);
        form.add("redirect_uri", properties.getResolvedRedirectUri());
        TokenResponse response = restClient.post()
                .uri("/api/oauth/token")
                .header(HttpHeaders.AUTHORIZATION, basicAuthHeader())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(TokenResponse.class);
        return toBundle(response);
    }

    public SsoTokenBundle refresh(String refreshToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "refresh_token");
        form.add("refresh_token", refreshToken);
        TokenResponse response = restClient.post()
                .uri("/api/oauth/token")
                .header(HttpHeaders.AUTHORIZATION, basicAuthHeader())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(TokenResponse.class);
        return toBundle(response);
    }

    public Authentication authenticateBearer(String accessToken) {
        Jwt jwt = decoder().decode(accessToken);
        return toAuthentication(jwt, accessToken);
    }

    public SsoTokenBundle getActiveBundle(HttpSession session) {
        Object value = session.getAttribute(SESSION_TOKEN_KEY);
        if (!(value instanceof SsoTokenBundle bundle)) {
            return null;
        }
        if (bundle.expiresAt().minusSeconds(15).isAfter(Instant.now())) {
            return bundle;
        }
        if (bundle.refreshToken() == null || bundle.refreshToken().isBlank()) {
            return bundle;
        }
        SsoTokenBundle refreshed = refresh(bundle.refreshToken());
        session.setAttribute(SESSION_TOKEN_KEY, refreshed);
        return refreshed;
    }

    public void storeState(HttpSession session, String state, String targetPath) {
        session.setAttribute(SESSION_STATE_PREFIX + state, targetPath);
    }

    public String consumeState(HttpSession session, String state) {
        String key = SESSION_STATE_PREFIX + state;
        Object value = session.getAttribute(key);
        session.removeAttribute(key);
        return value == null ? "/" : value.toString();
    }

    public String newState() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private SsoTokenBundle toBundle(TokenResponse response) {
        Jwt jwt = decoder().decode(response.accessToken());
        Authentication authentication = toAuthentication(jwt, response.accessToken());
        SsoPrincipal principal = (SsoPrincipal) authentication.getPrincipal();
        Instant expiresAt = Instant.now().plusSeconds(response.expiresIn());
        return new SsoTokenBundle(response.accessToken(), response.refreshToken(), expiresAt, principal);
    }

    private Authentication toAuthentication(Jwt jwt, String credential) {
        List<String> roles = extractRoles(jwt.getClaims().get("roles"));
        Collection<GrantedAuthority> authorities = roles.stream().map(role -> (GrantedAuthority) new SimpleGrantedAuthority(role)).toList();
        SsoPrincipal principal = new SsoPrincipal(
                jwt.getSubject(),
                asString(jwt.getClaims().get("username")),
                asString(jwt.getClaims().get("email")),
                asString(jwt.getClaims().get("tenant")),
                roles,
                jwt.getClaims());
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(principal, credential, authorities);
        authentication.setDetails(jwt.getClaims());
        return authentication;
    }

    private List<String> extractRoles(Object rolesClaim) {
        if (rolesClaim instanceof Collection<?> collection) {
            List<String> roles = new ArrayList<>();
            for (Object item : collection) {
                roles.add(String.valueOf(item));
            }
            return roles;
        }
        return List.of();
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private JwtDecoder decoder() {
        JwtDecoder local = jwtDecoder;
        if (local != null) {
            return local;
        }
        synchronized (this) {
            if (jwtDecoder == null) {
                String pem = restClient.get().uri("/api/oauth/public-key").retrieve().body(String.class);
                jwtDecoder = NimbusJwtDecoder.withPublicKey(parsePublicKey(pem)).build();
            }
            return jwtDecoder;
        }
    }

    private RSAPublicKey parsePublicKey(String pem) {
        try {
            String content = pem.replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] decoded = Base64.getDecoder().decode(content.getBytes(StandardCharsets.UTF_8));
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decoded);
            return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(keySpec);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to parse remote public key", ex);
        }
    }

    private String basicAuthHeader() {
        String raw = properties.getClientId() + ":" + properties.getClientSecret();
        return "Basic " + Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    public record TokenResponse(String accessToken, String refreshToken, String idToken, String tokenType,
                                long expiresIn, String scope) {
    }
}
