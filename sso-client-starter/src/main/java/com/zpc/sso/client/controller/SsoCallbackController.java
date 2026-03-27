package com.zpc.sso.client.controller;

import com.zpc.sso.client.service.SsoRemoteTokenService;
import com.zpc.sso.client.service.SsoTokenBundle;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SsoCallbackController {

    private final SsoRemoteTokenService tokenService;

    public SsoCallbackController(SsoRemoteTokenService tokenService) {
        this.tokenService = tokenService;
    }

    @GetMapping("${sso.client.callback-path:/login/oauth2/sso}")
    public void callback(@RequestParam("code") String code,
                         @RequestParam(value = "state", required = false) String state,
                         HttpServletRequest request,
                         HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(true);
        SsoTokenBundle bundle = tokenService.exchangeCode(code);
        session.setAttribute(SsoRemoteTokenService.SESSION_TOKEN_KEY, bundle);
        SecurityContextHolder.getContext().setAuthentication(tokenService.authenticateBearer(bundle.accessToken()));
        String target = state == null ? "/" : tokenService.consumeState(session, state);
        response.sendRedirect(target);
    }

    @GetMapping("/sso/login-failed")
    public void failed(HttpServletResponse response) throws IOException {
        response.sendError(HttpStatus.UNAUTHORIZED.value(), "SSO login failed");
    }
}
