package com.example.streaming;

import org.springframework.core.io.UrlResource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRange;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class MediaService {

    private final MediaRepository mediaRepository;
    private final Path root = Paths.get("uploads");

    public MediaService(MediaRepository mediaRepository) {
        this.mediaRepository = mediaRepository;
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize folder for upload!");
        }
    }

    public Media save(MultipartFile file) {
        try {
            return this.saveStreaming(file.getInputStream(), file.getOriginalFilename(), file.getContentType(), file.getSize());
        } catch (IOException e) {
            throw new RuntimeException("Could not store the file. Error: " + e.getMessage());
        }
    }

    public Media saveStreaming(InputStream inputStream, String originalFilename, String contentType, long size) {
        try {
            String filename = UUID.randomUUID() + "-" + originalFilename;
            Path target = this.root.resolve(filename);
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);

            Media media = new Media();
            media.setFilename(originalFilename);
            media.setPath(target.toAbsolutePath().toString());
            media.setSize((double) size);
            media.setMimeType(contentType);

            return mediaRepository.save(media);
        } catch (Exception e) {
            throw new RuntimeException("Could not store the file. Error: " + e.getMessage());
        }
    }

    public ResourceRegion getResourceRegion(UUID mediaId, HttpHeaders headers) {
        Media media = mediaRepository.findById(mediaId).orElseThrow(() -> new RuntimeException("Media not found"));
        try {
            UrlResource resource = new UrlResource("file:" + media.getPath());
            long contentLength = resource.contentLength();

            HttpRange range = headers.getRange().stream().findFirst().orElse(HttpRange.createByteRange(0));

            long start = range.getRangeStart(contentLength);
            long end = range.getRangeEnd(contentLength);
            long rangeLength = Math.min(1024 * 1024, end - start + 1);
            return new ResourceRegion(resource, start, rangeLength);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
