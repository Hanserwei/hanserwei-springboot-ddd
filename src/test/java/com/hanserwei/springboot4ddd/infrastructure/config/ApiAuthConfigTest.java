package com.hanserwei.springboot4ddd.infrastructure.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class ApiAuthConfigTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ConfigurationPropertiesAutoConfiguration.class))
            .withUserConfiguration(ApiAuthConfig.class)
            .withPropertyValues("apiauth.apps[0].app-code=ios1");

    @ParameterizedTest
    @ValueSource(strings = {"", "${MISSING_API_AUTH_SECRET_FOR_TEST}"})
    void productionRejectsBlankAndUnresolvedSecrets(String secret) {
        runner.withInitializer(context -> context.getEnvironment().setActiveProfiles("prod"))
                .withPropertyValues("apiauth.apps[0].secret-key=" + secret)
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasRootCauseMessage("生产环境必须配置调用方签名密钥，appCode=ios1");
                });
    }

    @Test
    void developmentStartsWithMissingSecretsButMarksThemUnusable() {
        runner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context.getBean(ApiAuthConfig.class).getAppConfigByCode("ios1").hasUsableSecret()).isFalse();
        });
    }
}
