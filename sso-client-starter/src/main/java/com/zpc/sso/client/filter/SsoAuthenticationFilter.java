package com.zpc.sso.client.filter;

import com.zpc.sso.client.properties.SsoClientProperties;
import com.zpc.sso.client.service.SsoRemoteTokenService;
import com.zpc.sso.client.service.SsoTokenBundle;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class SsoAuthenticationFilter extends OncePerRequestFilter {

    private final SsoRemoteTokenService tokenService;
    private final SsoClientProperties properties;

    public SsoAuthenticationFilter(SsoRemoteTokenService tokenService, SsoClientProperties properties) {
        this.tokenService = tokenService;
        this.properties = properties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Authentication authentication = resolveAuthentication(request);
                if (authentication != null) {
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (RuntimeException ignored) {
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.removeAttribute(SsoRemoteTokenService.SESSION_TOKEN_KEY);
                }
            }
        }
        filterChain.doFilter(request, response);
    }

    private Authentication resolveAuthentication(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (properties.isEnableBearerSupport() && authorization != null && authorization.startsWith("Bearer ")) {
            return tokenService.authenticateBearer(authorization.substring(7));
        }
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        SsoTokenBundle bundle = tokenService.getActiveBundle(session);
        if (bundle == null) {
            return null;
        }
        return tokenService.authenticateBearer(bundle.accessToken());
    }
}
