package com.zpc.sso.server.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sso.server")
public class SsoServerProperties {

    private String publicBaseUrl;
    private String issuer;
    private Duration accessTokenTtl = Duration.ofMinutes(30);
    private Duration refreshTokenTtl = Duration.ofDays(7);
    private Duration authCodeTtl = Duration.ofMinutes(2);
    private String bootstrapAdminUsername = "admin";
    private String bootstrapAdminPassword = "Admin@123";
    private String bootstrapAdminEmail = "admin@sso.local";
    private String bootstrapClientId = "demo-client";
    private String bootstrapClientSecret = "demo-secret";
    private String bootstrapClientBaseUrl;
    private String bootstrapClientRedirectUri;

    public String getPublicBaseUrl() {
        return publicBaseUrl;
    }

    public void setPublicBaseUrl(String publicBaseUrl) {
        this.publicBaseUrl = publicBaseUrl;
    }

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public String getResolvedIssuer() {
        if (hasText(issuer)) {
            return issuer.trim();
        }
        return requireText(publicBaseUrl, "sso.server.public-base-url or sso.server.issuer");
    }

    public Duration getAccessTokenTtl() {
        return accessTokenTtl;
    }

    public void setAccessTokenTtl(Duration accessTokenTtl) {
        this.accessTokenTtl = accessTokenTtl;
    }

    public Duration getRefreshTokenTtl() {
        return refreshTokenTtl;
    }

    public void setRefreshTokenTtl(Duration refreshTokenTtl) {
        this.refreshTokenTtl = refreshTokenTtl;
    }

    public Duration getAuthCodeTtl() {
        return authCodeTtl;
    }

    public void setAuthCodeTtl(Duration authCodeTtl) {
        this.authCodeTtl = authCodeTtl;
    }

    public String getBootstrapAdminUsername() {
        return bootstrapAdminUsername;
    }

    public void setBootstrapAdminUsername(String bootstrapAdminUsername) {
        this.bootstrapAdminUsername = bootstrapAdminUsername;
    }

    public String getBootstrapAdminPassword() {
        return bootstrapAdminPassword;
    }

    public void setBootstrapAdminPassword(String bootstrapAdminPassword) {
        this.bootstrapAdminPassword = bootstrapAdminPassword;
    }

    public String getBootstrapAdminEmail() {
        return bootstrapAdminEmail;
    }

    public void setBootstrapAdminEmail(String bootstrapAdminEmail) {
        this.bootstrapAdminEmail = bootstrapAdminEmail;
    }

    public String getBootstrapClientId() {
        return bootstrapClientId;
    }

    public void setBootstrapClientId(String bootstrapClientId) {
        this.bootstrapClientId = bootstrapClientId;
    }

    public String getBootstrapClientSecret() {
        return bootstrapClientSecret;
    }

    public void setBootstrapClientSecret(String bootstrapClientSecret) {
        this.bootstrapClientSecret = bootstrapClientSecret;
    }

    public String getBootstrapClientRedirectUri() {
        return bootstrapClientRedirectUri;
    }

    public void setBootstrapClientRedirectUri(String bootstrapClientRedirectUri) {
        this.bootstrapClientRedirectUri = bootstrapClientRedirectUri;
    }

    public String getBootstrapClientBaseUrl() {
        return bootstrapClientBaseUrl;
    }

    public void setBootstrapClientBaseUrl(String bootstrapClientBaseUrl) {
        this.bootstrapClientBaseUrl = bootstrapClientBaseUrl;
    }

    public String getResolvedBootstrapClientRedirectUri() {
        if (hasText(bootstrapClientRedirectUri)) {
            return bootstrapClientRedirectUri.trim();
        }
        return trimTrailingSlash(requireText(bootstrapClientBaseUrl,
                "sso.server.bootstrap-client-base-url or sso.server.bootstrap-client-redirect-uri"))
                + "/login/oauth2/sso";
    }

    private String requireText(String value, String propertyName) {
        if (!hasText(value)) {
            throw new IllegalStateException("Missing required property: " + propertyName);
        }
        return value.trim();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String trimTrailingSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
