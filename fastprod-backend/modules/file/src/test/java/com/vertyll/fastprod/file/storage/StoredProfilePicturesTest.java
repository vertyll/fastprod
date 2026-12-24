package com.vertyll.fastprod.file.storage;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import com.vertyll.fastprod.file.api.PictureCrop;
import com.vertyll.fastprod.sharedinfrastructure.exception.ApiException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StoredProfilePicturesTest {

    private static final int SIZE = 512;

    @TempDir
    private Path uploads;

    private StoredProfilePictures pictures;

    @BeforeEach
    void setUp() {
        PictureProperties properties = new PictureProperties(uploads, SIZE);
        pictures = new StoredProfilePictures(properties, new PictureImages(properties));
    }

    @Test
    void thePartChosenIsKeptScaledDown() throws IOException {
        String path = pictures.store(picture("png", 3000, 2000), new PictureCrop(500, 0, 2000, 2000));

        BufferedImage kept = ImageIO.read(uploads.resolve(path).toFile());
        assertEquals(SIZE, kept.getWidth());
        assertEquals(SIZE, kept.getHeight());
        assertTrue(path.matches("pictures/[0-9a-f-]{36}\\.jpg"), path);
    }

    @Test
    void aSmallPictureIsNotScaledUp() throws IOException {
        String path = pictures.store(picture("jpg", 120, 90), new PictureCrop(10, 0, 90, 90));

        assertEquals(90, ImageIO.read(uploads.resolve(path).toFile()).getWidth());
    }

    @Test
    void whatIsNoPictureIsRefusedWhateverItsNameSays() {
        MockMultipartFile text =
                new MockMultipartFile("picture", "me.png", "image/png", "text".getBytes(StandardCharsets.UTF_8));

        assertRefused(PictureImages.UNSUPPORTED, text, new PictureCrop(0, 0, 1, 1));
    }

    @Test
    void anotherFormatIsRefused() throws IOException {
        assertRefused(PictureImages.UNSUPPORTED, picture("gif", 10, 10), new PictureCrop(0, 0, 10, 10));
    }

    @Test
    void aPartOutsideThePictureIsRefused() throws IOException {
        assertRefused(PictureImages.CROP_INVALID, picture("png", 10, 10), new PictureCrop(5, 0, 6, 6));
        assertRefused(PictureImages.CROP_INVALID, picture("png", 10, 10), new PictureCrop(1, 0, Integer.MAX_VALUE, 6));
    }

    @Test
    void nothingToKeepIsRefused() {
        MockMultipartFile empty = new MockMultipartFile("picture", new byte[0]);

        assertRefused(StoredProfilePictures.REQUIRED, empty, new PictureCrop(0, 0, 1, 1));
    }

    @Test
    void aDeletedPictureIsGoneAndNoPictureIsNothingToDelete() throws IOException {
        String path = pictures.store(picture("png", 20, 20), new PictureCrop(0, 0, 20, 20));

        pictures.deleteAfterCommit(path);
        pictures.deleteAfterCommit(null);

        assertFalse(Files.exists(uploads.resolve(path)));
    }

    @Test
    void aPathOutsideTheDirectoryIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> pictures.deleteAfterCommit("../secret"));
    }

    @Test
    void thePictureIsReadUnderTheApi() {
        assertEquals("/api/pictures/a.jpg", pictures.url("pictures/a.jpg"));
        assertNull(pictures.url(null));
    }

    private void assertRefused(String code, MockMultipartFile picture, PictureCrop crop) {
        ApiException refusal = assertThrows(ApiException.class, () -> pictures.store(picture, crop));
        assertEquals(code, refusal.getMessage());
    }

    private static MockMultipartFile picture(String format, int width, int height) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), format, bytes);
        return new MockMultipartFile("picture", "me." + format, "image/" + format, bytes.toByteArray());
    }
}
