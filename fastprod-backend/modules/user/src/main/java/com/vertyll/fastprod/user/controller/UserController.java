package com.vertyll.fastprod.user.controller;

import jakarta.validation.Valid;

import org.jspecify.annotations.Nullable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.vertyll.fastprod.file.api.PictureCrop;
import com.vertyll.fastprod.user.dto.ProfileUpdateDto;
import com.vertyll.fastprod.user.dto.UserResponseDto;
import com.vertyll.fastprod.user.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management APIs")
public class UserController {

    private static final String SIGNED_IN = "isAuthenticated()";

    private final UserService userService;

    @GetMapping("/me")
    @PreAuthorize(SIGNED_IN)
    @Operation(summary = "Get current user profile")
    public ResponseEntity<UserResponseDto> getCurrentUser(@AuthenticationPrincipal Jwt token) {
        UserResponseDto user = userService.currentUser(token);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/me/profile")
    @PreAuthorize(SIGNED_IN)
    @Operation(summary = "Update current user profile")
    public ResponseEntity<UserResponseDto> updateProfile(
        @RequestBody @Valid ProfileUpdateDto dto,
        @AuthenticationPrincipal Jwt token
    ) {
        UserResponseDto user = userService.updateCurrentUserProfile(token, dto);
        return ResponseEntity.ok(user);
    }

    @PutMapping(path = "/me/picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize(SIGNED_IN)
    @Operation(summary = "Change current user's picture")
    public ResponseEntity<UserResponseDto> changePicture(
        @RequestPart(name = "picture", required = false) @Nullable MultipartFile picture,
        @Valid @ModelAttribute PictureCrop crop,
        @AuthenticationPrincipal Jwt token
    ) {
        return ResponseEntity.ok(userService.changeCurrentUserPicture(token, picture, crop));
    }

    @DeleteMapping("/me/picture")
    @PreAuthorize(SIGNED_IN)
    @Operation(summary = "Remove current user's picture")
    @ApiResponse(responseCode = "204", description = "No Content")
    public ResponseEntity<Void> removePicture(@AuthenticationPrincipal Jwt token) {
        userService.removeCurrentUserPicture(token);
        return ResponseEntity.noContent().build();
    }
}
