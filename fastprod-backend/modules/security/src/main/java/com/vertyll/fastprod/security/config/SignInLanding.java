package com.vertyll.fastprod.security.config;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.RequestCache;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

/**
 * Where a completed sign-in lands: Spring Security's saved request, the page {@link ReturnPage} kept, or FastProd's
 * start page. The page is used once.
 */
final class SignInLanding extends SavedRequestAwareAuthenticationSuccessHandler {

    /** The pages are the front end's, beside the API and not under it. */
    static final RedirectStrategy FRONT_END = (_, response, url) -> redirect(response, url);

    private final RequestCache requestCache = ReturnPage.requestCache();

    SignInLanding() {
        super();
        setRequestCache(requestCache);
        setDefaultTargetUrl("/");
        setRedirectStrategy(FRONT_END);
    }

    @Override
    public void onAuthenticationSuccess(
        HttpServletRequest request,
        HttpServletResponse response,
        Authentication authentication
    ) throws ServletException, IOException {
        super.onAuthenticationSuccess(request, response, authentication);
        requestCache.removeRequest(request, response);
    }

    @SuppressFBWarnings(value = "UNVALIDATED_REDIRECT", justification = "ReturnPage keeps only a path on this site")
    private static void redirect(HttpServletResponse response, String url) throws IOException {
        response.sendRedirect(url);
    }
}
