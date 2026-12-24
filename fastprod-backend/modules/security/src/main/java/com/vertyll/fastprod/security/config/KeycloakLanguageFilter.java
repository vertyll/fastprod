package com.vertyll.fastprod.security.config;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestRedirectFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import com.vertyll.fastprod.security.keycloak.KeycloakAccounts;
import com.vertyll.fastprod.sharedinfrastructure.enums.Language;

/**
 * Before an account action, stores FastProd's language on the account, as Keycloak shows a signed-in person their
 * account's language rather than the one asked for. The language comes from the {@code lang} cookie, which the
 * front-end keeps in step with the one chosen on Keycloak's pages.
 */
final class KeycloakLanguageFilter extends OncePerRequestFilter {

    private static final RequestMatcher SIGN_IN = PathPatternRequestMatcher.withDefaults()
        .matcher(OAuth2AuthorizationRequestRedirectFilter.DEFAULT_AUTHORIZATION_REQUEST_BASE_URI + "/**");

    private final SessionAccessTokens sessionAccessTokens;
    private final KeycloakAccounts accounts;

    KeycloakLanguageFilter(SessionAccessTokens sessionAccessTokens, KeycloakAccounts accounts) {
        super();
        this.sessionAccessTokens = sessionAccessTokens;
        this.accounts = accounts;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain chain
    ) throws ServletException, IOException {
        if (SIGN_IN.matches(request) && KeycloakAccounts.asksForAccountAction(
            request
        ) && SecurityContextHolder.getContext().getAuthentication() instanceof OAuth2AuthenticationToken session) {
            Language language = RequestLanguage.of(request);
            sessionAccessTokens.current(session, request, response)
                .ifPresent(accessToken -> accounts.keepLanguage(accessToken, language));
        }
        chain.doFilter(request, response);
    }
}
