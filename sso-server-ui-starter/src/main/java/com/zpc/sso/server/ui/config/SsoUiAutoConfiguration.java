package com.zpc.sso.server.ui.config;

import com.zpc.sso.server.ui.controller.SsoOfficialUiController;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Controller;

@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(Controller.class)
@EnableConfigurationProperties(SsoUiProperties.class)
@ConditionalOnProperty(prefix = "sso.ui", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SsoUiAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public SsoOfficialUiController ssoOfficialUiController() {
        return new SsoOfficialUiController();
    }
}
