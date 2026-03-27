package com.zpc.sso.server.service;

import com.zpc.sso.server.config.SsoServerProperties;
import com.zpc.sso.server.domain.SsoClient;
import com.zpc.sso.server.domain.SsoUser;
import com.zpc.sso.server.repository.SsoClientRepository;
import com.zpc.sso.server.repository.SsoUserRepository;
import java.util.LinkedHashSet;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BootstrapDataInitializer implements ApplicationRunner {

    private final SsoUserRepository userRepository;
    private final SsoClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final SsoServerProperties properties;

    public BootstrapDataInitializer(SsoUserRepository userRepository,
                                    SsoClientRepository clientRepository,
                                    PasswordEncoder passwordEncoder,
                                    SsoServerProperties properties) {
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        String redirectUri = properties.getResolvedBootstrapClientRedirectUri();

        if (userRepository.findByUsername(properties.getBootstrapAdminUsername().toLowerCase()).isEmpty()) {
            UserService.RegistrationCommand command = new UserService.RegistrationCommand(
                    properties.getBootstrapAdminUsername(),
                    properties.getBootstrapAdminEmail(),
                    properties.getBootstrapAdminPassword(),
                    "SSO Admin",
                    "platform");
            userRepository.saveAndFlush(toAdminEntity(command));
        }

        if (clientRepository.findByClientId(properties.getBootstrapClientId()).isEmpty()) {
            SsoClient client = new SsoClient();
            client.setClientId(properties.getBootstrapClientId());
            client.setClientSecretHash(passwordEncoder.encode(properties.getBootstrapClientSecret()));
            client.setRedirectUris(new LinkedHashSet<>());
            client.getRedirectUris().add(redirectUri);
            client.setScopes(new LinkedHashSet<>());
            client.getScopes().add("openid");
            client.getScopes().add("profile");
            client.getScopes().add("email");
            client.getScopes().add("service.read");
            client.setGrantTypes(new LinkedHashSet<>());
            client.getGrantTypes().add("authorization_code");
            client.getGrantTypes().add("refresh_token");
            client.getGrantTypes().add("client_credentials");
            clientRepository.save(client);
            return;
        }

        clientRepository.findByClientId(properties.getBootstrapClientId()).ifPresent(client -> {
            client.getRedirectUris().add(redirectUri);
            client.getScopes().add("openid");
            client.getScopes().add("profile");
            client.getScopes().add("email");
            client.getScopes().add("service.read");
            client.getGrantTypes().add("authorization_code");
            client.getGrantTypes().add("refresh_token");
            client.getGrantTypes().add("client_credentials");
            clientRepository.save(client);
        });
    }

    private SsoUser toAdminEntity(UserService.RegistrationCommand command) {
        SsoUser user = new SsoUser();
        user.setUsername(command.username().trim().toLowerCase());
        user.setEmail(command.email().trim().toLowerCase());
        user.setDisplayName(command.displayName());
        user.setTenantCode(command.tenantCode());
        user.setPasswordHash(passwordEncoder.encode(command.password()));
        user.setRoles(new LinkedHashSet<>());
        user.getRoles().add("ROLE_ADMIN");
        user.getRoles().add("ROLE_USER");
        return user;
    }
}
