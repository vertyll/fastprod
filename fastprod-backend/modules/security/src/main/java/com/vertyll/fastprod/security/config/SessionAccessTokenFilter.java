package com.vertyll.fastprod.security.config;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Signs a request in with the access token its session holds, as the bearer token it stands for would, so an endpoint
 * sees one kind of caller.
 */
final class SessionAccessTokenFilter extends OncePerRequestFilter {
    private final SessionAccessTokens accessTokens;
    private final Converter<Jwt, AbstractAuthenticationToken> accounts;

    SessionAccessTokenFilter(SessionAccessTokens accessTokens, Converter<Jwt, AbstractAuthenticationToken> accounts) {
        super();
        this.accessTokens = accessTokens;
        this.accounts = accounts;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain chain
    ) throws ServletException, IOException {
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        if (current instanceof OAuth2AuthenticationToken session) {
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            accessTokens.current(session, request, response)
                .ifPresent(token -> context.setAuthentication(accounts.convert(token)));
            SecurityContextHolder.setContext(context);
        }
        chain.doFilter(request, response);
    }
}
