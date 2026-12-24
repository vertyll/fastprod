package com.vertyll.fastprod.file.storage;

import java.nio.file.Path;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("application.file.uploads")
record PictureProperties(@NotNull Path fileOutputPath, @NotNull @Positive Integer pictureSize) {

    Path root() {
        return fileOutputPath.toAbsolutePath().normalize();
    }
}
