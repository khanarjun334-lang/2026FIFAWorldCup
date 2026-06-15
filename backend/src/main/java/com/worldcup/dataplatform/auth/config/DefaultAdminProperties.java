package com.worldcup.dataplatform.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.default-admin")
public class DefaultAdminProperties {

    private boolean checkOnStartup = true;
    private boolean enabled = true;
    private String username = "admin";
    private String fixedPasswordHash = "$2a$10$D35Kh7Hyf4XKMQHWj3P3JuZUYTvvD.EZPz6njbtwptTOnbQlp2aDm";

    public boolean isCheckOnStartup() {
        return checkOnStartup;
    }

    public void setCheckOnStartup(boolean checkOnStartup) {
        this.checkOnStartup = checkOnStartup;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFixedPasswordHash() {
        return fixedPasswordHash;
    }

    public void setFixedPasswordHash(String fixedPasswordHash) {
        this.fixedPasswordHash = fixedPasswordHash;
    }
}
