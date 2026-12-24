package com.vertyll.fastprod.file.storage;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.vertyll.fastprod.file.api.PictureCrop;
import com.vertyll.fastprod.sharedinfrastructure.exception.ApiException;

import lombok.RequiredArgsConstructor;

/** Cuts and scales pictures. Only what is kept is decoded, so a small file cannot unpack into a huge image. */
@Component
@RequiredArgsConstructor
class PictureImages {

    static final String UNSUPPORTED = "errors.picture.unsupported";
    static final String CROP_INVALID = "errors.picture.cropInvalid";

    private static final Set<String> SUPPORTED_FORMATS = Set.of("jpeg", "png");

    /** Above it, a picture is refused before it is decoded. */
    private static final long MOST_PIXELS = 100_000_000;

    private final PictureProperties properties;

    BufferedImage cropAndScale(MultipartFile file, PictureCrop crop) {
        try (InputStream input = file.getInputStream();
                ImageInputStream image = ImageIO.createImageInputStream(input)) {
            Iterator<ImageReader> readers =
                    image == null ? Collections.emptyIterator() : ImageIO.getImageReaders(image);
            if (!readers.hasNext()) {
                throw new ApiException(UNSUPPORTED, HttpStatus.BAD_REQUEST);
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(image);
                return scaled(read(reader, crop));
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new ApiException(UNSUPPORTED, HttpStatus.BAD_REQUEST, e);
        }
    }

    private BufferedImage read(ImageReader reader, PictureCrop crop) throws IOException {
        long width = reader.getWidth(0);
        long height = reader.getHeight(0);
        if (!SUPPORTED_FORMATS.contains(reader.getFormatName().toLowerCase(Locale.ROOT))
                || width * height > MOST_PIXELS) {
            throw new ApiException(UNSUPPORTED, HttpStatus.BAD_REQUEST);
        }
        if ((long) crop.x() + crop.width() > width || (long) crop.y() + crop.height() > height) {
            throw new ApiException(CROP_INVALID, HttpStatus.BAD_REQUEST);
        }
        ImageReadParam part = reader.getDefaultReadParam();
        part.setSourceRegion(new Rectangle(crop.x(), crop.y(), crop.width(), crop.height()));
        // Twice the size kept is enough for the smooth scaling that follows.
        int step = Math.max(1, Math.min(crop.width(), crop.height()) / (2 * properties.pictureSize()));
        part.setSourceSubsampling(step, step, 0, 0);
        return reader.read(0, part);
    }

    private BufferedImage scaled(BufferedImage image) {
        int longest = Math.max(image.getWidth(), image.getHeight());
        double ratio = Math.min(1.0, (double) properties.pictureSize() / longest);
        int width = Math.max(1, (int) Math.round(image.getWidth() * ratio));
        int height = Math.max(1, (int) Math.round(image.getHeight() * ratio));
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = result.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, width, height);
            graphics.drawImage(image, 0, 0, width, height, null);
        } finally {
            graphics.dispose();
        }
        return result;
    }
}
