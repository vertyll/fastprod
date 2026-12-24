package com.vertyll.fastprod.file.storage;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import com.vertyll.fastprod.file.api.PictureCrop;
import com.vertyll.fastprod.file.api.ProfilePictures;
import com.vertyll.fastprod.sharedinfrastructure.exception.ApiException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
class StoredProfilePictures implements ProfilePictures {

    /** Where the files under the upload folder are served. */
    static final String SERVED_UNDER = "/api/";

    /** Both the directory the pictures are in and the path they are served under. */
    static final String DIRECTORY = "pictures";

    static final String REQUIRED = "errors.picture.required";

    private final PictureProperties properties;
    private final PictureImages images;

    @Override
    public String store(@Nullable MultipartFile picture, PictureCrop crop) {
        if (picture == null || picture.isEmpty()) {
            throw new ApiException(REQUIRED, HttpStatus.BAD_REQUEST);
        }
        BufferedImage image = images.cropAndScale(picture, crop);
        String path = DIRECTORY + "/" + UUID.randomUUID() + ".jpg";
        Path file = resolve(path);
        try {
            Files.createDirectories(Objects.requireNonNull(file.getParent()));
            ImageIO.write(image, "jpg", file.toFile());
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to store the picture", e);
        }
        discardOnRollback(path);
        return path;
    }

    @Override
    public void deleteAfterCommit(@Nullable String path) {
        if (path == null) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    delete(path);
                }
            });
        } else {
            delete(path);
        }
    }

    @Override
    public @Nullable String url(@Nullable String path) {
        return path == null ? null : SERVED_UNDER + path;
    }

    private void discardOnRollback(String path) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) {
                        delete(path);
                    }
                }
            });
        }
    }

    private void delete(String path) {
        try {
            Files.deleteIfExists(resolve(path));
        } catch (IOException e) {
            log.warn("Failed to delete the picture {}", path, e);
        }
    }

    private Path resolve(String path) {
        Path root = properties.root();
        Path resolved = root.resolve(path).normalize();
        if (!resolved.startsWith(root)) {
            throw new IllegalArgumentException("The path leaves the directory for pictures: " + path);
        }
        return resolved;
    }
}
