package com.vertyll.fastprod.file.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import lombok.RequiredArgsConstructor;

/** Serves the pictures. A picture never changes under its address, so a browser keeps it. */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(PictureProperties.class)
@RequiredArgsConstructor
class PictureWebConfig implements WebMvcConfigurer {

    private static final Duration PICTURE_CACHE = Duration.ofDays(365);

    private final PictureProperties properties;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path pictures = properties.root().resolve(StoredProfilePictures.DIRECTORY);
        try {
            Files.createDirectories(pictures);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to create the directory for pictures " + pictures, e);
        }
        registry.addResourceHandler(StoredProfilePictures.SERVED_UNDER + StoredProfilePictures.DIRECTORY + "/**")
            .addResourceLocations(pictures.toUri().toString())
            .setCacheControl(CacheControl.maxAge(PICTURE_CACHE).cachePublic().immutable());
    }
}
