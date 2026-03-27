package com.zpc.sso.client.config;

import com.zpc.sso.client.controller.SsoCallbackController;
import com.zpc.sso.client.filter.SsoAuthenticationFilter;
import com.zpc.sso.client.properties.SsoClientProperties;
import com.zpc.sso.client.service.SsoRemoteTokenService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.client.RestClient;

@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass({HttpSecurity.class, RestClient.class})
@EnableConfigurationProperties(SsoClientProperties.class)
@ConditionalOnProperty(prefix = "sso.client", name = {"auth-server", "client-id", "client-secret"})
public class SsoClientAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RestClient ssoRestClient(RestClient.Builder builder, SsoClientProperties properties) {
        return builder.baseUrl(properties.getAuthServer()).build();
    }

    @Bean
    public SsoRemoteTokenService ssoRemoteTokenService(RestClient restClient, SsoClientProperties properties) {
        return new SsoRemoteTokenService(restClient, properties);
    }

    @Bean
    public SsoRedirectAuthenticationEntryPoint ssoRedirectAuthenticationEntryPoint(SsoClientProperties properties,
                                                                                   SsoRemoteTokenService tokenService) {
        return new SsoRedirectAuthenticationEntryPoint(properties, tokenService);
    }

    @Bean
    public SsoAuthenticationFilter ssoAuthenticationFilter(SsoRemoteTokenService tokenService,
                                                           SsoClientProperties properties) {
        return new SsoAuthenticationFilter(tokenService, properties);
    }

    @Bean
    public SsoCallbackController ssoCallbackController(SsoRemoteTokenService tokenService) {
        return new SsoCallbackController(tokenService);
    }

    @Bean
    public SecurityFilterChain ssoSecurityFilterChain(HttpSecurity http,
                                                      SsoClientProperties properties,
                                                      SsoAuthenticationFilter ssoAuthenticationFilter,
                                                      SsoRedirectAuthenticationEntryPoint authenticationEntryPoint) throws Exception {
        List<String> permitPaths = new ArrayList<>(properties.getPermitPaths());
        permitPaths.add(properties.getCallbackPath());
        permitPaths.add("/sso/login-failed");
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers(properties.getCallbackPath()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(permitPaths.toArray(String[]::new)).permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex.authenticationEntryPoint(authenticationEntryPoint))
                .addFilterBefore(ssoAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .logout(logout -> logout.logoutSuccessHandler((request, response, authentication) -> {
                    if (request.getSession(false) != null) {
                        request.getSession(false).invalidate();
                    }
                    response.sendRedirect(properties.getAuthServer() + "/logout");
                }));
        return http.build();
    }
}
