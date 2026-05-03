package com.example.streaming;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/media")
public class MediaController {

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @GetMapping(value = "/{id}/stream", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<ResourceRegion> getMedia(@PathVariable UUID id, @RequestHeader HttpHeaders headers) {
        ResourceRegion region = mediaService.getResourceRegion(id, headers);
        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .contentType(MediaType.parseMediaType("video/mp4"))
                .body(region);
    }


    @PostMapping("/upload")
    public ResponseEntity<Media> uploadStreaming(
            HttpServletRequest request,
            @RequestHeader("X-File-Name") String fileName,
            @RequestHeader("Content-Type") String contentType,
            @RequestHeader("Content-Length") long contentLength) throws java.io.IOException {

        Media media = mediaService.saveStreaming(request.getInputStream(), fileName, contentType, contentLength);
        return ResponseEntity.ok(media);
    }

}
