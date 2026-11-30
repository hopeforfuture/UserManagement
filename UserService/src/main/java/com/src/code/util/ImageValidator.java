
package com.src.code.util;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.src.code.exception.user.InvalidImageException;

@Component
public class ImageValidator {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    public void validate(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return;
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidImageException(
                    "Image size cannot exceed 5 MB"
            );
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equalsIgnoreCase("image/jpeg") ||
                        contentType.equalsIgnoreCase("image/png"))) {

            throw new InvalidImageException(
                    "Only JPEG and PNG images are allowed"
            );
        }

        try {
            BufferedImage image = ImageIO.read(
                    new ByteArrayInputStream(file.getBytes())
            );

            if (image == null ||
                    image.getWidth() <= 0 ||
                    image.getHeight() <= 0) {

                throw new InvalidImageException(
                        "Uploaded file is not a valid image"
                );
            }

        } catch (IOException ex) {

            throw new InvalidImageException(
                    "Unable to read uploaded image"
            );
        }
    }
}
