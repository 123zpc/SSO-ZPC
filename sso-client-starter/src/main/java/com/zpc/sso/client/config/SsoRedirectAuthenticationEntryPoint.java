package com.zpc.sso.client.config;

import com.zpc.sso.client.properties.SsoClientProperties;
import com.zpc.sso.client.service.SsoRemoteTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.util.UriComponentsBuilder;

public class SsoRedirectAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final SsoClientProperties properties;
    private final SsoRemoteTokenService tokenService;

    public SsoRedirectAuthenticationEntryPoint(SsoClientProperties properties, SsoRemoteTokenService tokenService) {
        this.properties = properties;
        this.tokenService = tokenService;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
        if (isApiRequest(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"message\":\"Unauthorized\"}");
            return;
        }
        String state = tokenService.newState();
        String target = request.getRequestURI() + (request.getQueryString() == null ? "" : "?" + request.getQueryString());
        tokenService.storeState(request.getSession(true), state, target);
        String authorizeUrl = UriComponentsBuilder.fromUriString(properties.getAuthServer() + "/oauth2/authorize")
                .queryParam("response_type", "code")
                .queryParam("client_id", properties.getClientId())
                .queryParam("redirect_uri", properties.getResolvedRedirectUri())
                .queryParam("scope", properties.getScope())
                .queryParam("state", state)
                .encode()
                .build()
                .toUriString();
        response.sendRedirect(authorizeUrl);
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String accept = request.getHeader(HttpHeaders.ACCEPT);
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        return request.getRequestURI().startsWith("/api/")
                || (accept != null && accept.contains(MediaType.APPLICATION_JSON_VALUE))
                || authorization != null;
    }
}
