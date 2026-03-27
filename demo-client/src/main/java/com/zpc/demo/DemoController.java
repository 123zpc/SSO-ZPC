package com.zpc.demo;

import com.zpc.sso.client.service.SsoPrincipal;
import java.security.Principal;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class DemoController {

    @GetMapping("/")
    public Map<String, Object> home() {
        return Map.of(
                "service", "demo-client",
                "message", "这是接入 SSO Starter 的示例服务。访问 /profile 会自动跳转到统一登录。",
                "secureEndpoints", new String[]{"/profile", "/api/secure"});
    }

    @GetMapping("/profile")
    public Map<String, Object> profile(Authentication authentication) {
        SsoPrincipal principal = (SsoPrincipal) authentication.getPrincipal();
        return Map.of(
                "name", principal.getName(),
                "email", principal.getEmail(),
                "tenant", principal.getTenant(),
                "roles", principal.getRoles(),
                "claims", principal.getClaims());
    }

    @GetMapping("/api/secure")
    public Map<String, Object> secure(Authentication authentication, Principal principal) {
        return Map.of(
                "principal", principal.getName(),
                "authorities", authentication.getAuthorities(),
                "authenticated", authentication.isAuthenticated());
    }
}
