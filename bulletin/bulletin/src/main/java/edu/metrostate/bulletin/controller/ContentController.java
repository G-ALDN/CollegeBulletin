package edu.metrostate.bulletin.controller;

import edu.metrostate.bulletin.model.Content;
import edu.metrostate.bulletin.model.Image;
import edu.metrostate.bulletin.service.ContentService;
import edu.metrostate.bulletin.service.ImageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/content")
public class ContentController {

    private final ContentService contentService;
    private final ImageService imageService;

    public ContentController(ContentService contentService, ImageService imageService) {
        this.contentService = contentService;
        this.imageService = imageService;
    }

    // CREATE
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Content> createContent(
            @RequestParam String title,
            @RequestParam String category,
            @RequestParam String description,
            @RequestParam String author,
            @RequestParam(required = false) MultipartFile image) throws IOException {

        Content content = new Content();
        content.setTitle(title);
        content.setDescription(description);
        content.setAuthor(author);
        content.setDate(LocalDate.now(ZoneId.of("America/Chicago")));
        content.setCategory(category);

        if (image != null && !image.isEmpty()) {
            Image uploadedImage = imageService.uploadImage(image);
            content.setImagePath("/api/v1/images/" + uploadedImage.getFileName());
        }
        Content savedContent = contentService.addContent(content);
        return ResponseEntity.ok(savedContent);
    }

    // READ ALL with optional search and category filter
    @GetMapping("")
    public ResponseEntity<List<Content>> getContent(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String searchTerm) {

        List<Content> contents = contentService.getAllContents();

        // Filtering by category
        if (category != null && !category.isEmpty()) {
            contents = contents.stream()
                    .filter(content -> content.getCategory() != null && content.getCategory().equalsIgnoreCase(category))
                    .collect(Collectors.toList());
        }

        // Filtering by search term in title or description
        if (searchTerm != null && !searchTerm.isEmpty()) {
            String searchTermLower = searchTerm.toLowerCase();
            contents = contents.stream()
                    .filter(content -> (content.getTitle() != null && content.getTitle().toLowerCase().contains(searchTermLower)) ||
                                      (content.getDescription() != null && content.getDescription().toLowerCase().contains(searchTermLower)))
                    .collect(Collectors.toList());
        }
        return ResponseEntity.ok(contents);
    }

    // READ ONE
    @GetMapping("/{id}")
    public ResponseEntity<?> getContentById(@PathVariable Long id) {
        Optional<Content> contentOptional = contentService.findById(id);
        if (!contentOptional.isPresent()) {
            return new ResponseEntity<>("Content not found", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(contentOptional.get());
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<?> updateContent(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam String category,
            @RequestParam String description,
            @RequestParam String author,
            @RequestParam(required = false) MultipartFile image) throws IOException {

        Optional<Content> contentOptional = contentService.findById(id);
        if (!contentOptional.isPresent()) {
            return new ResponseEntity<>("Content not found", HttpStatus.NOT_FOUND);
        }

        Content content = contentOptional.get();

        // Only allow update if the user is the author
        if (!content.getAuthor().equals(author)) {
            return new ResponseEntity<>("Unauthorized", HttpStatus.FORBIDDEN);
        }

        content.setTitle(title);
        content.setDescription(description);
        content.setAuthor(author);
        content.setDate(LocalDate.now(ZoneId.of("America/Chicago")));
        content.setCategory(category);

        if (image != null && !image.isEmpty()) {
            Image uploadedImage = imageService.uploadImage(image);
            content.setImagePath("/api/v1/images/" + uploadedImage.getFileName());
        }

        Content updatedContent = contentService.updateContent(content);
        return ResponseEntity.ok(updatedContent);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteContent(@PathVariable Long id, @RequestParam String author) {
        Optional<Content> contentOptional = contentService.findById(id);
        if (!contentOptional.isPresent()) {
            return new ResponseEntity<>("Content not found", HttpStatus.NOT_FOUND);
        }

        Content content = contentOptional.get();

        // Only allow deletion if the user is the author
        if (!content.getAuthor().equals(author)) {
            return new ResponseEntity<>("Unauthorized", HttpStatus.FORBIDDEN);
        }

        contentService.deleteContent(id);
        return ResponseEntity.ok("Content deleted");
    }
}
