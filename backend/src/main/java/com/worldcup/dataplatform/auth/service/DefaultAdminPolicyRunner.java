package com.worldcup.dataplatform.auth.service;

import com.worldcup.dataplatform.auth.config.DefaultAdminProperties;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;

@Component
public class DefaultAdminPolicyRunner implements SmartInitializingSingleton {

    private final DefaultAdminProperties properties;
    private final DefaultAdminPolicy defaultAdminPolicy;

    public DefaultAdminPolicyRunner(DefaultAdminProperties properties, DefaultAdminPolicy defaultAdminPolicy) {
        this.properties = properties;
        this.defaultAdminPolicy = defaultAdminPolicy;
    }

    @Override
    public void afterSingletonsInstantiated() {
        if (properties.isCheckOnStartup()) {
            defaultAdminPolicy.enforceStartupPolicy();
        }
    }
}
