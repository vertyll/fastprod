package com.vertyll.fastprod.security.config;

import jakarta.servlet.http.HttpServletRequest;

import org.jspecify.annotations.Nullable;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestCustomizers;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestRedirectFilter;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;

import com.vertyll.fastprod.security.keycloak.KeycloakAccounts;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

final class LocalizedAuthorizationRequestResolver implements OAuth2AuthorizationRequestResolver {

    /** Opens Keycloak on its page for a new account. */
    static final String REGISTER_PARAMETER = "register";

    private final DefaultOAuth2AuthorizationRequestResolver delegate;

    LocalizedAuthorizationRequestResolver(ClientRegistrationRepository registrations) {
        this.delegate = new DefaultOAuth2AuthorizationRequestResolver(
            registrations,
            OAuth2AuthorizationRequestRedirectFilter.DEFAULT_AUTHORIZATION_REQUEST_BASE_URI
        );
        this.delegate.setAuthorizationRequestCustomizer(OAuth2AuthorizationRequestCustomizers.withPkce());
    }

    @Override
    public @Nullable OAuth2AuthorizationRequest resolve(HttpServletRequest request) {
        return localized(request, delegate.resolve(request));
    }

    @Override
    public @Nullable OAuth2AuthorizationRequest resolve(HttpServletRequest request, String clientRegistrationId) {
        return localized(request, delegate.resolve(request, clientRegistrationId));
    }

    @SuppressFBWarnings(value = "SERVLET_PARAMETER", justification = "Only whether the parameter is there is read")
    private static @Nullable OAuth2AuthorizationRequest localized(
        HttpServletRequest request,
        @Nullable OAuth2AuthorizationRequest authorization
    ) {
        if (authorization == null) {
            return null;
        }
        ReturnPage.remember(request);
        boolean register = request.getParameter(REGISTER_PARAMETER) != null;
        String language = RequestLanguage.of(request).code();
        return OAuth2AuthorizationRequest.from(authorization).additionalParameters(parameters -> {
            parameters.put("ui_locales", language);
            KeycloakAccounts.passOnAccountAction(request, parameters);
            if (register) {
                parameters.put("prompt", "create");
            }
        }).build();
    }
}
