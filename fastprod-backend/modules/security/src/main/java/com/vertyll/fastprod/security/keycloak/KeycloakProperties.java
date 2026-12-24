package com.vertyll.fastprod.security.keycloak;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.jspecify.annotations.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Where Keycloak is and how FastProd signs people in to it, for the security set-up and the account API alike. */
@Validated
@ConfigurationProperties("application.keycloak")
public record KeycloakProperties(
    @NotBlank String realmUrl,
    @Nullable String backchannelRealmUrl,
    @NotBlank String audience,
    @Valid @NotNull SignIn signIn
) {

    /** The address in Keycloak's realm the browser is sent to. */
    public String endpoint(String name) {
        return realmUrl + protocol(name);
    }

    /** The address in Keycloak's realm FastProd calls itself, which may differ from the browser's. */
    public String backchannelEndpoint(String name) {
        return backchannel() + protocol(name);
    }

    /** The realm's address as FastProd reaches it from inside the cluster. */
    public String backchannel() {
        return backchannelRealmUrl == null || backchannelRealmUrl.isBlank() ? realmUrl : backchannelRealmUrl;
    }

    private static String protocol(String name) {
        return "/protocol/openid-connect/" + name;
    }

    /** The client people sign in through. */
    public record SignIn(@NotBlank String clientId, @NotBlank String clientSecret) {
        @Override
        public String toString() {
            return "SignIn[clientId=" + clientId + ", clientSecret=***]";
        }
    }
}
