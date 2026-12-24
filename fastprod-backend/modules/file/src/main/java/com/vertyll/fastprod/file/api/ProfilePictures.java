package com.vertyll.fastprod.file.api;

import org.jspecify.annotations.Nullable;
import org.springframework.web.multipart.MultipartFile;

/** The pictures people show on their profiles, kept as files beside the database. */
public interface ProfilePictures {

    /**
     * Keeps the part of the picture named by the crop, scaled down, and forgets it when the transaction is rolled back.
     *
     * @return the path the picture is kept under
     * @throws com.vertyll.fastprod.sharedinfrastructure.exception.ApiException {@code errors.picture.required},
     *     {@code errors.picture.unsupported} or {@code errors.picture.cropInvalid}
     */
    String store(@Nullable MultipartFile picture, PictureCrop crop);

    /** Removes the picture kept under the path once the transaction commits. */
    void deleteAfterCommit(@Nullable String path);

    /** The address a browser on the application's own site reads the picture at. */
    @Nullable
    String url(@Nullable String path);
}
