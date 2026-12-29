package com.vertyll.fastprod.user.controller;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vertyll.fastprod.user.dto.SessionResponseDto;
import com.vertyll.fastprod.user.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/** What the front end asks first: who is signed in, answered to a visitor as well. */
@RestController
@SecurityRequirements
@RequestMapping("/session")
@RequiredArgsConstructor
@Tag(name = "Session", description = "The signed-in person")
public class SessionController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get the signed-in person, or nobody")
    public SessionResponseDto session(@AuthenticationPrincipal @Nullable Jwt token) {
        return new SessionResponseDto(token == null ? null : userService.currentUser(token));
    }
}
