package com.example.backend.util;

import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

public class FileUploadUtil {

    private static final String UPLOAD_DIR = "uploads/profile-images/";
    private static final int MIN_DIMENSION = 100;
    private static final int MAX_DIMENSION = 250;

    public static String saveProfileImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return "default_profile_image.jpg";
        }

        String contentType = file.getContentType();
        if (contentType == null || !(contentType.equals("image/jpeg")
                || contentType.equals("image/png") || contentType.equals("image/gif"))) {
            throw new IllegalArgumentException("Slika mora biti u JPG, PNG ili GIF formatu.");
        }

        BufferedImage image = ImageIO.read(file.getInputStream());
        if (image == null) {
            throw new IllegalArgumentException("Fajl nije validna slika.");
        }
        int width = image.getWidth();
        int height = image.getHeight();
        if (width < MIN_DIMENSION || height < MIN_DIMENSION) {
            throw new IllegalArgumentException("Slika mora biti minimalno 100x100 px.");
        }
        if (width > MAX_DIMENSION || height > MAX_DIMENSION) {
            throw new IllegalArgumentException("Slika mora biti maksimalno 250x250 px.");
        }

        // VAZNO: apsolutna putanja, da transferTo() ne pise u Tomcat-ov temp folder
        Path uploadPath = Paths.get(UPLOAD_DIR).toAbsolutePath();
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String extension = contentType.equals("image/png") ? ".png"
                : contentType.equals("image/gif") ? ".gif" : ".jpg";
        String fileName = UUID.randomUUID() + extension;

        File dest = uploadPath.resolve(fileName).toFile();
        file.transferTo(dest);

        return fileName;
    }

    private static final String UPLOAD_DIR_PROIZVODI = "uploads/product-images/";

    public static String saveProductImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String contentType = file.getContentType();
        if (contentType == null || !(contentType.equals("image/jpeg")
                || contentType.equals("image/png") || contentType.equals("image/gif"))) {
            throw new IllegalArgumentException("Slika mora biti u JPG, PNG ili GIF formatu.");
        }

        // VAZNO: apsolutna putanja, isti razlog kao gore
        Path uploadPath = Paths.get(UPLOAD_DIR_PROIZVODI).toAbsolutePath();
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String extension = contentType.equals("image/png") ? ".png"
                : contentType.equals("image/gif") ? ".gif" : ".jpg";
        String fileName = UUID.randomUUID() + extension;

        File dest = uploadPath.resolve(fileName).toFile();
        file.transferTo(dest);

        return fileName;
    }
}