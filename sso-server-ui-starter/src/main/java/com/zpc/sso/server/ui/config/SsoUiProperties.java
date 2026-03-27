package com.zpc.sso.server.ui.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sso.ui")
public class SsoUiProperties {

    private boolean enabled = true;
    private String brandName = "ZPC SSO";
    private String subtitle = "统一身份入口，可直接启用，也可以替换成你自己的前端。";
    private String consoleTitle = "统一身份控制台";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getConsoleTitle() {
        return consoleTitle;
    }

    public void setConsoleTitle(String consoleTitle) {
        this.consoleTitle = consoleTitle;
    }
}
