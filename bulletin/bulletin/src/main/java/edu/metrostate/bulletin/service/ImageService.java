package edu.metrostate.bulletin.service;

import edu.metrostate.bulletin.model.Image;
import edu.metrostate.bulletin.repo.ImageRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.UUID;

@Service
public class ImageService {
    private final String UPLOAD_DIR = "uploads/";

    @Autowired
    private ImageRepo imageRepository;

    public Image uploadImage(MultipartFile file) throws IOException {
        // Ensure the directory exists
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs(); // Create directories if missing
        }

        // Save the file with a unique name
        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(UPLOAD_DIR, filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Save the image record in the database (optional)
        Image image = new Image();
        image.setFileName(filename);
        image.setFilePath(filePath.toString()); // Store file path in DB
        return imageRepository.save(image);
    }

    public byte[] getImage(Long id) throws IOException {
        Image image = imageRepository.findById(id)
                .orElseThrow(() -> new FileNotFoundException("Image not found"));
        return Files.readAllBytes(Paths.get(image.getFilePath()));
    }

    public void deleteImage(Long imageId) throws IOException {
        // Find the image in the database by ID
        Optional<Image> imageOpt = imageRepository.findById(imageId);
        if (imageOpt.isEmpty()) {
            throw new IllegalArgumentException("Image not found with ID: " + imageId);
        }

        Image image = imageOpt.get();

        // Get the file path from the database
        Path filePath = Paths.get(image.getFilePath());

        // Delete the file from the file system
        if (Files.exists(filePath)) {
            Files.delete(filePath); // Delete the actual image file
        } else {
            throw new FileNotFoundException("Image file not found at " + filePath);
        }

        // Delete the image record from the database
        imageRepository.delete(image);
    }
}
