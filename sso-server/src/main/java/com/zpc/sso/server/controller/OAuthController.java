package com.zpc.sso.server.controller;

import com.zpc.sso.server.service.OAuthService;
import com.zpc.sso.server.service.TokenService;
import com.zpc.sso.server.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping
public class OAuthController {

    private final OAuthService oAuthService;
    private final TokenService tokenService;
    private final UserService userService;

    public OAuthController(OAuthService oAuthService, TokenService tokenService, UserService userService) {
        this.oAuthService = oAuthService;
        this.tokenService = tokenService;
        this.userService = userService;
    }

    @GetMapping("/oauth2/authorize")
    public ResponseEntity<Void> authorize(@RequestParam("client_id") String clientId,
                                          @RequestParam("redirect_uri") String redirectUri,
                                          @RequestParam(value = "scope", required = false) String scope,
                                          @RequestParam(value = "state", required = false) String state,
                                          Authentication authentication,
                                          HttpServletRequest request) {
        String redirect = oAuthService.createAuthorizationRedirect(
                clientId,
                redirectUri,
                scope,
                state,
                userService.getRequiredByUsername(authentication.getName()),
                request.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, redirect)
                .build();
    }

    @PostMapping(value = "/api/oauth/token", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public TokenResponse token(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
                               @RequestParam MultiValueMap<String, String> form,
                               HttpServletRequest httpRequest) {
        ClientCredentials credentials = resolveClientCredentials(authorization, first(form, "client_id", "clientId"), first(form, "client_secret", "clientSecret"));
        String grantType = first(form, "grant_type", "grantType");
        TokenService.IssuedTokens tokens;
        switch (grantType) {
            case "authorization_code" -> tokens = oAuthService.exchangeAuthorizationCode(
                    credentials.clientId(),
                    credentials.clientSecret(),
                    first(form, "code"),
                    first(form, "redirect_uri", "redirectUri"),
                    httpRequest.getRemoteAddr());
            case "refresh_token" -> tokens = oAuthService.refreshTokens(
                    credentials.clientId(),
                    credentials.clientSecret(),
                    first(form, "refresh_token", "refreshToken"),
                    httpRequest.getRemoteAddr());
            case "client_credentials" -> tokens = oAuthService.issueClientCredentials(
                    credentials.clientId(),
                    credentials.clientSecret(),
                    first(form, "scope"),
                    httpRequest.getRemoteAddr());
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported grant_type");
        }
        return new TokenResponse(
                tokens.accessToken(),
                tokens.refreshToken(),
                tokens.idToken(),
                "Bearer",
                tokens.expiresIn(),
                String.join(" ", tokens.scopes()));
    }

    @PostMapping(value = "/api/oauth/introspect", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public Map<String, Object> introspect(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
                                          @RequestParam MultiValueMap<String, String> form,
                                          HttpServletRequest httpRequest) {
        ClientCredentials credentials = resolveClientCredentials(authorization, first(form, "client_id", "clientId"), first(form, "client_secret", "clientSecret"));
        return oAuthService.introspect(credentials.clientId(), credentials.clientSecret(), first(form, "token"), httpRequest.getRemoteAddr());
    }

    @GetMapping(value = "/api/oauth/public-key", produces = MediaType.TEXT_PLAIN_VALUE)
    public String publicKey() {
        return tokenService.getPublicKeyPem();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
    }

    private ClientCredentials resolveClientCredentials(String authorization, String requestClientId, String requestClientSecret) {
        if (authorization != null && authorization.startsWith("Basic ")) {
            String raw = new String(Base64.getDecoder().decode(authorization.substring(6)), StandardCharsets.UTF_8);
            String[] parts = raw.split(":", 2);
            if (parts.length == 2) {
                return new ClientCredentials(parts[0], parts[1]);
            }
        }
        if (requestClientId == null || requestClientSecret == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing client credentials");
        }
        return new ClientCredentials(requestClientId, requestClientSecret);
    }

    private String first(MultiValueMap<String, String> form, String... keys) {
        for (String key : keys) {
            String value = form.getFirst(key);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private record ClientCredentials(String clientId, String clientSecret) {
    }

    public record TokenResponse(String accessToken, String refreshToken, String idToken, String tokenType,
                                long expiresIn, String scope) {
    }
}
