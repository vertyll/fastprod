package com.vertyll.fastprod.security.config;

import java.util.Collection;

import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.boot.web.server.autoconfigure.ServerProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.oauth2.client.endpoint.OAuth2AccessTokenResponseClient;
import org.springframework.security.oauth2.client.endpoint.OAuth2AuthorizationCodeGrantRequest;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestRedirectFilter;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import com.vertyll.fastprod.security.keycloak.KeycloakAccounts;
import com.vertyll.fastprod.security.keycloak.KeycloakProperties;
import com.vertyll.fastprod.sharedinfrastructure.config.ApplicationProperties;

import tools.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig {

    private static final String LOGIN_PATH = "/oauth2/authorization/" + KeycloakSignInConfig.REGISTRATION_ID;

    private static final String CSRF_COOKIE = "XSRF-TOKEN";

    private static final String HOST_PREFIX = "__Host-";

    private static final String[] PUBLIC_ENDPOINTS = {
        "/api/session",
        "/api/translations/**",
        "/api/pictures/**",
        "/v3/api-docs/**",
        "/swagger-ui/**",
        "/swagger-ui.html",
        "/actuator/health",
        "/actuator/health/**",
        "/error"
    };

    @Bean
    SecurityFilterChain securityFilterChain(
        HttpSecurity http,
        CookieCsrfTokenRepository csrfTokenRepository,
        ClientRegistrationRepository clientRegistrations,
        OAuth2AuthorizedClientRepository authorizedClients,
        OAuth2AccessTokenResponseClient<OAuth2AuthorizationCodeGrantRequest> authorizationCodeTokens,
        SessionAccessTokens sessionAccessTokens,
        KeycloakAccounts keycloakAccounts,
        ApplicationProperties application,
        ObjectMapper objectMapper
    ) {
        ProblemSecurityHandlers problems = new ProblemSecurityHandlers(objectMapper);
        JwtAuthenticationConverter accounts = keycloakTokens();
        SimpleUrlAuthenticationFailureHandler signInFailed =
                new SimpleUrlAuthenticationFailureHandler("/?login=failed");
        signInFailed.setRedirectStrategy(SignInLanding.FRONT_END);
        http.authorizeHttpRequests(
            authorize -> authorize.requestMatchers(PUBLIC_ENDPOINTS).permitAll().anyRequest().authenticated()
        )
            .oauth2Login(
                login -> login.loginPage(LOGIN_PATH)
                    .authorizationEndpoint(
                        endpoint -> endpoint.authorizationRequestResolver(
                            new LocalizedAuthorizationRequestResolver(clientRegistrations)
                        )
                    )
                    .tokenEndpoint(token -> token.accessTokenResponseClient(authorizationCodeTokens))
                    .authorizedClientRepository(authorizedClients)
                    .successHandler(new SignInLanding())
                    .failureHandler(signInFailed)
            )
            .logout(
                logout -> logout.logoutUrl("/api/auth/logout")
                    .logoutSuccessHandler(
                        new LogoutUrlResponder(clientRegistrations, application.frontend().url(), objectMapper)
                    )
            )
            .oauth2ResourceServer(
                resourceServer -> resourceServer.jwt(jwt -> jwt.jwtAuthenticationConverter(accounts))
                    .authenticationEntryPoint(problems)
                    .accessDeniedHandler(problems)
            )
            .csrf(
                csrf -> csrf.spa()
                    .csrfTokenRepository(csrfTokenRepository)
                    .ignoringRequestMatchers(new BearerTokenRequests())
            )
            .exceptionHandling(
                exceptions -> exceptions.authenticationEntryPoint(problems).accessDeniedHandler(problems)
            )
            .requestCache(RequestCacheConfigurer::disable)
            .addFilterBefore(
                new SessionAccessTokenFilter(sessionAccessTokens, accounts),
                AnonymousAuthenticationFilter.class
            )
            .addFilterBefore(
                new KeycloakLanguageFilter(sessionAccessTokens, keycloakAccounts),
                OAuth2AuthorizationRequestRedirectFilter.class
            );
        return http.build();
    }

    @Bean
    // The front end reads the CSRF token from this cookie, so it cannot be HttpOnly.
    @SuppressWarnings("java:S3330")
    CookieCsrfTokenRepository csrfTokenRepository(ServerProperties server) {
        CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        boolean secure = Boolean.TRUE.equals(server.getServlet().getSession().getCookie().getSecure());
        // The __Host- prefix keeps a sibling host from planting its own token, and requires Secure, which plain HTTP
        // cannot have.
        repository.setCookieName(secure ? HOST_PREFIX + CSRF_COOKIE : CSRF_COOKIE);
        repository.setCookiePath("/");
        repository.setCookieCustomizer(cookie -> cookie.secure(secure).sameSite("Lax"));
        return repository;
    }

    @Bean
    // Spring Security 7.2 takes only RestOperations for the key set; RestClient follows in
    // https://github.com/spring-projects/spring-security/issues/19027
    @SuppressWarnings("removal")
    JwtDecoder jwtDecoder(KeycloakProperties keycloak, RestTemplateBuilder restTemplates) {
        // Boot's builder calls the key set with the timeouts of spring.http.clients.
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(keycloak.backchannelEndpoint("certs"))
            .restOperations(restTemplates.build())
            .build();
        decoder.setJwtValidator(tokenValidator(keycloak));
        return decoder;
    }

    static OAuth2TokenValidator<Jwt> tokenValidator(KeycloakProperties keycloak) {
        return new DelegatingOAuth2TokenValidator<>(
            JwtValidators.createDefaultWithIssuer(keycloak.realmUrl()),
            new JwtClaimValidator<Collection<String>>(
                JwtClaimNames.AUD,
                audience -> audience != null && audience.contains(keycloak.audience())
            )
        );
    }

    private static JwtAuthenticationConverter keycloakTokens() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoles());
        converter.setPrincipalClaimName(StandardClaimNames.EMAIL);
        return converter;
    }
}
