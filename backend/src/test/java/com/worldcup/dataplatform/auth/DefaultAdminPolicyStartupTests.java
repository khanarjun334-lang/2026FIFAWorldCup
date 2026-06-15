package com.worldcup.dataplatform.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.worldcup.dataplatform.DataPlatformApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.jdbc.core.JdbcTemplate;

class DefaultAdminPolicyStartupTests {

    private static final String DEFAULT_ADMIN_SQL = "classpath:sql/default-admin-policy-test-data.sql";
    private static final String FOUNDATION_SCHEMA_SQL = "classpath:sql/foundation-test-schema.sql";

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withUserConfiguration(DataPlatformApplication.class)
            .withPropertyValues(
                    "spring.datasource.url=jdbc:h2:mem:default_admin_policy;MODE=MySQL;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1",
                    "spring.datasource.username=sa",
                    "spring.datasource.password=",
                    "spring.datasource.driver-class-name=org.h2.Driver",
                    "spring.flyway.enabled=false",
                    "spring.sql.init.mode=always",
                    "spring.sql.init.schema-locations=" + FOUNDATION_SCHEMA_SQL,
                    "spring.sql.init.data-locations=" + DEFAULT_ADMIN_SQL,
                    "mybatis.mapper-locations=classpath*:mapper/**/*.xml",
                    "mybatis.configuration.map-underscore-to-camel-case=true",
                    "app.internal-auth.token=internal-test-token",
                    "app.internal-auth.signature-secret=internal-test-secret",
                    "app.default-admin.check-on-startup=true"
            );

    @Test
    void stagingRejectsSeededFixedDefaultAdmin() {
        contextRunner
                .withPropertyValues("spring.profiles.active=staging")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .isNotNull();
                    assertThat(rootCause(context.getStartupFailure()).getMessage())
                            .contains("fixed default admin");
                });
    }

    @Test
    void productionRejectsSeededFixedDefaultAdminEvenIfAllowFlagIsSet() {
        contextRunner
                .withPropertyValues(
                        "spring.profiles.active=production",
                        "app.default-admin.allow-fixed-password=true"
                )
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(rootCause(context.getStartupFailure()).getMessage())
                            .contains("fixed default admin");
                });
    }

    @Test
    void productionCanDisableSeededDefaultAdminAtStartup() {
        contextRunner
                .withPropertyValues(
                        "spring.profiles.active=production",
                        "app.default-admin.enabled=false"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    Integer enabled = context.getBean(JdbcTemplate.class).queryForObject(
                            "SELECT enabled FROM admin_users WHERE username = 'admin'",
                            Integer.class
                    );
                    assertThat(enabled).isZero();
                });
    }

    @Test
    void localProfileAllowsSeededDefaultAdminForDevelopment() {
        contextRunner
                .withPropertyValues("spring.profiles.active=local")
                .run(context -> assertThat(context).hasNotFailed());
    }

    private Throwable rootCause(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        return current;
    }
}
