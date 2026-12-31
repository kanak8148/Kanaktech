package com.ecom.controller;

import com.ecom.exception.ApiException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    private final String uploadDir;

    public ImageController(@Value("${app.upload-dir}") String uploadDir) {
        this.uploadDir = uploadDir;
    }

    // GET /api/images/shirt1.jpg  (public)
    @GetMapping("/{name}")
    public ResponseEntity<Resource> getImage(@PathVariable String name) throws IOException {
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();

        // Path traversal se bachne ke liye sirf file ka naam lete hain (../../etc/passwd wale attack ko block)
        Path fileName = Paths.get(name).getFileName();
        if (fileName == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Image not found");
        }
        Path file = dir.resolve(fileName).normalize();

        if (!file.startsWith(dir) || !Files.isRegularFile(file)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Image not found");
        }

        String contentType = Files.probeContentType(file);
        MediaType mediaType = contentType != null
                ? MediaType.parseMediaType(contentType)
                : MediaType.APPLICATION_OCTET_STREAM;

        return ResponseEntity.ok().contentType(mediaType).body(new FileSystemResource(file));
    }
}
