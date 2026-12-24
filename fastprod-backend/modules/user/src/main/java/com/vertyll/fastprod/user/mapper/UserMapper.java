package com.vertyll.fastprod.user.mapper;

import org.jspecify.annotations.Nullable;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import com.vertyll.fastprod.file.api.ProfilePictures;
import com.vertyll.fastprod.sharedinfrastructure.enums.RoleType;
import com.vertyll.fastprod.sharedinfrastructure.mapper.MapStructConfig;
import com.vertyll.fastprod.user.dto.UserResponseDto;
import com.vertyll.fastprod.user.entity.Role;
import com.vertyll.fastprod.user.entity.User;

@Mapper(config = MapStructConfig.class)
public interface UserMapper {

    @Mapping(target = "isVerified", source = "verified")
    @Mapping(target = "pictureUrl", source = "picturePath", qualifiedByName = "pictureUrl")
    UserResponseDto toResponseDto(User user, @Context ProfilePictures pictures);

    @Named("pictureUrl")
    default @Nullable String pictureUrl(@Nullable String picturePath, @Context ProfilePictures pictures) {
        return pictures.url(picturePath);
    }

    default RoleType roleToName(Role role) {
        return role.getName();
    }
}
