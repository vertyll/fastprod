package com.vertyll.fastprod.user.service;

import org.jspecify.annotations.Nullable;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.multipart.MultipartFile;

import com.vertyll.fastprod.file.api.PictureCrop;
import com.vertyll.fastprod.user.dto.ProfileUpdateDto;
import com.vertyll.fastprod.user.dto.UserResponseDto;

public interface UserService {
    UserResponseDto currentUser(Jwt token);

    UserResponseDto updateCurrentUserProfile(Jwt token, ProfileUpdateDto dto);

    UserResponseDto changeCurrentUserPicture(Jwt token, @Nullable MultipartFile picture, PictureCrop crop);

    void removeCurrentUserPicture(Jwt token);
}
