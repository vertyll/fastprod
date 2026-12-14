package com.vertyll.fastprod.user.identity;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.jspecify.annotations.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("application.keycloak")
public record KeycloakAdminProperties(
    @NotBlank String realmUrl,
    @Nullable String backchannelRealmUrl,
    @Valid @NotNull Admin admin
) {
    private static final String REALMS = "/realms/";

    public String serverUrl() {
        String base = backchannelRealmUrl == null || backchannelRealmUrl.isBlank() ? realmUrl : backchannelRealmUrl;
        return base.substring(0, base.indexOf(REALMS));
    }

    public String realm() {
        return realmUrl.substring(realmUrl.indexOf(REALMS) + REALMS.length());
    }

    public record Admin(@NotBlank String clientId, @NotBlank String clientSecret) {
        @Override
        public String toString() {
            return "Admin[clientId=" + clientId + ", clientSecret=***]";
        }
    }
}
