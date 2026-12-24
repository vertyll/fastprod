package com.vertyll.fastprod.security.config;

import java.util.Arrays;
import java.util.Optional;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import com.vertyll.fastprod.sharedinfrastructure.enums.Language;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

/**
 * The language the reader uses here, which the front-end keeps in the {@code lang} cookie in step with the one
 * chosen on Keycloak's pages, and which Keycloak's pages are opened in.
 */
final class RequestLanguage {

    static final String COOKIE = "lang";

    private RequestLanguage() {
    }

    /** The language of this request's cookie, or the default when it names none the application has. */
    @SuppressFBWarnings(
        value = "COOKIE_USAGE",
        justification = "The language is no secret, and only one the application has is taken"
    )
    static Language of(HttpServletRequest request) {
        return Language
            .fromCode(
                Optional.ofNullable(request.getCookies())
                    .flatMap(
                        cookies -> Arrays.stream(cookies).filter(cookie -> COOKIE.equals(cookie.getName())).findFirst()
                    )
                    .map(Cookie::getValue)
                    .orElse(null)
            )
            .orElse(Language.DEFAULT);
    }
}
