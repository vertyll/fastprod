package com.vertyll.fastprod;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.oauth2.client.endpoint.OAuth2AccessTokenResponseClient;
import org.springframework.security.oauth2.client.endpoint.OAuth2AuthorizationCodeGrantRequest;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.endpoint.OAuth2AccessTokenResponse;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoderFactory;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** A whole sign-in and the session it leaves in Redis, with Keycloak's token endpoint and keys stood in for. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class SignInTest {

    private static final String SIGN_IN = "/oauth2/authorization/keycloak";
    private static final String KEYCLOAK = "http://localhost:9000/realms/fastprod/protocol/openid-connect";
    private static final String RENAME = "{\"first_name\":\"Janina\",\"last_name\":\"Nowak\"}";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    OAuth2AccessTokenResponseClient<OAuth2AuthorizationCodeGrantRequest> codeTokens;

    @MockitoBean
    JwtDecoderFactory<ClientRegistration> idTokenDecoders;

    @MockitoBean
    JwtDecoder accessTokens;

    @BeforeEach
    void keycloakIssuesTokens() {
        when(codeTokens.getTokenResponse(any())).thenReturn(
            OAuth2AccessTokenResponse.withToken("access-token")
                .tokenType(OAuth2AccessToken.TokenType.BEARER)
                .expiresIn(300)
                .refreshToken("refresh-token")
                .scopes(Set.of("openid", "profile", "email"))
                .additionalParameters(Map.of(OidcParameterNames.ID_TOKEN, "id-token"))
                .build()
        );
    }

    @Test
    void aVisitorIsNobodyAndReadsTheMessages() throws Exception {
        mvc.perform(get("/session")).andExpect(status().isOk()).andExpect(jsonPath("$.user").isEmpty());
        mvc.perform(get("/translations/pl")).andExpect(status().isOk());
        mvc.perform(get("/employees")).andExpect(status().isUnauthorized());
        mvc.perform(get("/pictures/missing.jpg")).andExpect(status().isNotFound());
    }

    @Test
    void theSessionSignsItsRequestsInWithTheRolesOfItsToken() throws Exception {
        accessTokenWith("MANAGER");
        SignedIn person = signIn(null);

        mvc.perform(get("/session").cookie(person.cookies()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.user.email").value("jan@example.com"))
            .andExpect(jsonPath("$.user.roles[0]").value("MANAGER"));
        mvc.perform(
            get("/employees?limit=2&sort=-last_name&first_name=nobody").header("Prefer", "return=total-count")
                .cookie(person.cookies())
        )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items").isEmpty())
            .andExpect(jsonPath("$.total").value(0))
            .andExpect(header().string("Preference-Applied", "return=total-count"))
            .andExpect(header().stringValues("Vary", hasItem("Prefer")))
            .andExpect(
                jsonPath("$.self")
                    .value("http://localhost:4200/api/employees?limit=2&sort=-last_name&first_name=nobody")
            )
            .andExpect(jsonPath("$.last").value(containsString("&first_name=nobody&cursor=")))
            .andExpect(jsonPath("$.next").doesNotExist());
        mvc.perform(get("/employees?cursor=nonsense").cookie(person.cookies())).andExpect(status().isBadRequest());
        mvc.perform(get("/employees?limit=101").cookie(person.cookies()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.limit[0]").value("validation.page.limitMax"));
        mvc.perform(get("/employees?sort=password").cookie(person.cookies())).andExpect(status().isBadRequest());
        mvc.perform(get("/employees/first").cookie(person.cookies())).andExpect(status().isNotFound());
        mvc.perform(get("/admin/translations").cookie(person.cookies())).andExpect(status().isForbidden());
    }

    @Test
    void aWriteThroughTheSessionNeedsTheCsrfTokenAndABearerTokenDoesNot() throws Exception {
        accessTokenWith("USER");
        SignedIn person = signIn(null);
        String broken = "{\"first_name\":\"\",\"last_name\":\"\"}";

        mvc.perform(
            put("/users/me/profile").cookie(person.cookies()).contentType(MediaType.APPLICATION_JSON).content(RENAME)
        ).andExpect(status().isForbidden());
        mvc.perform(
            put("/users/me/profile").cookie(person.cookies())
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(broken)
        ).andExpect(status().isBadRequest());
        mvc.perform(
            put("/users/me/profile").header(HttpHeaders.AUTHORIZATION, "Bearer access-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(broken)
        ).andExpect(status().isBadRequest());
    }

    @Test
    void signingOutEndsTheSessionAndNamesKeycloaksPage() throws Exception {
        accessTokenWith("USER");
        SignedIn person = signIn(null);

        mvc.perform(post("/auth/logout").cookie(person.cookies()).with(csrf()))
            .andExpect(status().isOk())
            .andExpect(
                jsonPath(
                    "$.logout_url",
                    allOf(
                        startsWith(KEYCLOAK + "/logout?"),
                        containsString("id_token_hint=id-token"),
                        containsString("post_logout_redirect_uri=http://localhost:4200/")
                    )
                )
            );
        mvc.perform(get("/session").cookie(person.cookies())).andExpect(jsonPath("$.user").isEmpty());
    }

    @Test
    void aSignInReturnsToThePageItWasStartedFromBesideTheApi() {
        accessTokenWith("USER");

        assertEquals("/employees?page=2", signIn("/employees?page=2").landing());
        assertEquals("/", signIn(null).landing());
        assertEquals("/", signIn("//evil.test/").landing());
    }

    @Test
    void theSignInGoesToKeycloakWithPkceInTheChosenLanguage() throws Exception {
        mvc.perform(get(SIGN_IN).cookie(new Cookie("lang", "en")))
            .andExpect(status().isFound())
            .andExpect(
                header().string(
                    HttpHeaders.LOCATION,
                    allOf(
                        startsWith(KEYCLOAK + "/auth?"),
                        containsString("client_id=fastprod-frontend"),
                        containsString("code_challenge_method=S256"),
                        containsString("ui_locales=en"),
                        containsString("redirect_uri=http://localhost:4200/login/oauth2/code/keycloak"),
                        not(containsString("prompt="))
                    )
                )
            );
        mvc.perform(get(SIGN_IN).param("register", ""))
            .andExpect(
                header().string(
                    HttpHeaders.LOCATION,
                    allOf(containsString("prompt=create"), containsString("ui_locales=pl"))
                )
            );
    }

    @Test
    void onlyAnAccountActionAPersonMayStartIsPassedOn() throws Exception {
        String remove = "delete_credential:90062308-97cf-410a-afe5-06680a07a349";
        for (String action : List.of("UPDATE_PASSWORD", "CONFIGURE_TOTP", remove)) {
            mvc.perform(get(SIGN_IN).param("kc_action", action))
                .andExpect(header().string(HttpHeaders.LOCATION, containsString("kc_action=" + action)));
        }
        mvc.perform(get(SIGN_IN).param("kc_action", "delete_account"))
            .andExpect(header().string(HttpHeaders.LOCATION, not(containsString("kc_action"))));
    }

    private SignedIn signIn(String page) {
        MockHttpServletRequestBuilder authorize = get(SIGN_IN);
        if (page != null) {
            authorize.param("return_to", page);
        }
        MockHttpServletResponse started = MockMvcTester.create(mvc).perform(authorize).getResponse();
        Map<String, String> query = queryOf(Objects.requireNonNull(started.getRedirectedUrl(), "goes to Keycloak"));
        when(idTokenDecoders.createDecoder(any())).thenReturn(_ -> idToken(query.get(OidcParameterNames.NONCE)));

        MockHttpServletResponse callback = MockMvcTester.create(mvc)
            .perform(
                get("/login/oauth2/code/keycloak").param("code", "code")
                    .param("state", query.get("state"))
                    .cookie(started.getCookies())
            )
            .getResponse();
        return new SignedIn(callback.getCookies(), callback.getRedirectedUrl());
    }

    private void accessTokenWith(String role) {
        when(accessTokens.decode("access-token")).thenReturn(
            token("access-token").claim("given_name", "Jan")
                .claim("family_name", "Kowalski")
                .claim("realm_access", Map.of("roles", List.of(role)))
                .build()
        );
    }

    private static Jwt idToken(String nonce) {
        return token("id-token").issuer("http://localhost:9000/realms/fastprod")
            .audience(List.of("fastprod-frontend"))
            .claim("azp", "fastprod-frontend")
            .claim(OidcParameterNames.NONCE, nonce)
            .build();
    }

    private static Jwt.Builder token(String value) {
        return Jwt.withTokenValue(value)
            .header("alg", "RS256")
            .subject("2b1c7a52-3c1e-4d2a-9f5b-6e8d7c1a2b3c")
            .claim("email", "jan@example.com")
            .claim("email_verified", true)
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(300));
    }

    private static Map<String, String> queryOf(String url) {
        Map<String, String> query = new HashMap<>();
        UriComponentsBuilder.fromUri(URI.create(url))
            .build()
            .getQueryParams()
            .forEach((name, values) -> query.put(name, URLDecoder.decode(values.getFirst(), StandardCharsets.UTF_8)));
        return query;
    }

    private record SignedIn(Cookie[] cookies, String landing) {
    }
}
