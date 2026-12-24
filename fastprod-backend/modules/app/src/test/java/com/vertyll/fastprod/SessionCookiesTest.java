package com.vertyll.fastprod;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The cookies as the running server sets them: only a real server applies the session cookie's settings. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class SessionCookiesTest {

    @LocalServerPort
    int port;

    @Test
    void theSessionCookieIsForThisHostOverTlsAndHiddenFromScripts() throws IOException, InterruptedException {
        String cookie = cookie("/oauth2/authorization/keycloak", "__Host-FASTPROD_SESSION=");

        for (String attribute : List.of("; Path=/;", "; Secure", "; HttpOnly", "; SameSite=Lax")) {
            assertTrue(cookie.contains(attribute), cookie);
        }
        assertFalse(cookie.contains("Domain="), cookie);
    }

    @Test
    void theCsrfCookieIsForThisHostOverTlsAndReadByTheFrontEnd() throws IOException, InterruptedException {
        String cookie = cookie("/api/session", "__Host-XSRF-TOKEN=");

        for (String attribute : List.of("; Path=/;", "; Secure", "; SameSite=Lax")) {
            assertTrue(cookie.contains(attribute), cookie);
        }
        assertFalse(cookie.contains("Domain="), cookie);
        assertFalse(cookie.contains("HttpOnly"), cookie);
    }

    private String cookie(String path, String prefix) throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpResponse<Void> response = client.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build(),
                HttpResponse.BodyHandlers.discarding()
            );
            List<String> cookies = response.headers()
                .allValues("Set-Cookie")
                .stream()
                .filter(cookie -> cookie.startsWith(prefix))
                .toList();
            assertEquals(1, cookies.size(), prefix);
            return cookies.getFirst();
        }
    }
}
