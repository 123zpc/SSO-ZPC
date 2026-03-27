package com.zpc.sso.client.properties;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sso.client")
public class SsoClientProperties {

    private boolean enabled = true;
    private String authServer;
    private String clientId;
    private String clientSecret;
    private String publicBaseUrl;
    private String redirectUri;
    private String callbackPath = "/login/oauth2/sso";
    private String scope = "openid profile email";
    private List<String> permitPaths = new ArrayList<>(List.of("/error", "/favicon.ico"));
    private boolean enableBearerSupport = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getAuthServer() {
        return authServer;
    }

    public void setAuthServer(String authServer) {
        this.authServer = authServer;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public String getRedirectUri() {
        return redirectUri;
    }

    public void setRedirectUri(String redirectUri) {
        this.redirectUri = redirectUri;
    }

    public String getPublicBaseUrl() {
        return publicBaseUrl;
    }

    public void setPublicBaseUrl(String publicBaseUrl) {
        this.publicBaseUrl = publicBaseUrl;
    }

    public String getResolvedRedirectUri() {
        if (hasText(redirectUri)) {
            return redirectUri.trim();
        }
        if (!hasText(publicBaseUrl)) {
            throw new IllegalStateException("Missing required property: sso.client.redirect-uri or sso.client.public-base-url");
        }
        return trimTrailingSlash(publicBaseUrl.trim()) + callbackPath;
    }

    public String getCallbackPath() {
        return callbackPath;
    }

    public void setCallbackPath(String callbackPath) {
        this.callbackPath = callbackPath;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public List<String> getPermitPaths() {
        return permitPaths;
    }

    public void setPermitPaths(List<String> permitPaths) {
        this.permitPaths = permitPaths;
    }

    public boolean isEnableBearerSupport() {
        return enableBearerSupport;
    }

    public void setEnableBearerSupport(boolean enableBearerSupport) {
        this.enableBearerSupport = enableBearerSupport;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String trimTrailingSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
