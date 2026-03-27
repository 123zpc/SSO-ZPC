package com.zpc.sso.server.controller;

import com.zpc.sso.server.config.SsoServerProperties;
import com.zpc.sso.server.service.AuditLogService;
import com.zpc.sso.server.service.UserService;
import com.zpc.sso.server.ui.config.SsoUiProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class AuthApiController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final AuditLogService auditLogService;
    private final SsoServerProperties properties;
    private final ObjectProvider<SsoUiProperties> uiPropertiesProvider;

    public AuthApiController(UserService userService,
                             AuthenticationManager authenticationManager,
                             SecurityContextRepository securityContextRepository,
                             AuditLogService auditLogService,
                             SsoServerProperties properties,
                             ObjectProvider<SsoUiProperties> uiPropertiesProvider) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.auditLogService = auditLogService;
        this.properties = properties;
        this.uiPropertiesProvider = uiPropertiesProvider;
    }

    @PostMapping("/auth/login")
    public UserService.UserProfile login(@Valid @RequestBody LoginRequest request,
                                         HttpServletRequest httpRequest,
                                         HttpServletResponse httpResponse) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, httpRequest, httpResponse);

            userService.markLoginSuccess(authentication.getName());
            auditLogService.log("LOGIN_SUCCESS", authentication.getName(), null, httpRequest.getRemoteAddr(), "api_login");
            return userService.getProfileByUsername(authentication.getName());
        } catch (AuthenticationException ex) {
            auditLogService.log("LOGIN_FAILURE", request.username(), null, httpRequest.getRemoteAddr(), "api_login");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserService.UserProfile register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(new UserService.RegistrationCommand(
                request.username(),
                request.email(),
                request.password(),
                request.displayName(),
                request.tenantCode() == null ? "default" : request.tenantCode()));
    }

    @GetMapping("/me")
    public UserService.UserProfile me(Authentication authentication) {
        return userService.getProfileByUsername(authentication.getName());
    }

    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        auditLogService.log("LOGOUT", authentication == null ? null : authentication.getName(), null, request.getRemoteAddr(), "api_logout");
        SecurityContextHolder.clearContext();
    }

    @GetMapping("/system/info")
    public SystemInfoResponse systemInfo() {
        SsoUiProperties ui = uiPropertiesProvider.getIfAvailable(SsoUiProperties::new);
        return new SystemInfoResponse(
                properties.getResolvedIssuer(),
                properties.getBootstrapClientId(),
                "/oauth2/authorize",
                "/api/oauth/token",
                "/api/oauth/public-key",
                "/login",
                "/register",
                "/sso/console",
                ui.getBrandName(),
                ui.getSubtitle(),
                ui.getConsoleTitle());
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {
    }

    public record RegisterRequest(
            @NotBlank String username,
            @NotBlank @Email String email,
            @NotBlank String password,
            @NotBlank String displayName,
            String tenantCode) {
    }

    public record SystemInfoResponse(String issuer, String defaultClientId, String authorizationEndpoint,
                                     String tokenEndpoint, String publicKeyEndpoint,
                                     String loginPage, String registerPage, String consolePage,
                                     String brandName, String subtitle, String consoleTitle) {
    }
}
