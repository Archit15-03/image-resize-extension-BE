package com.resizer.version1.controller;
import com.resizer.version1.service.ImageService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    private final ImageService imageService;

    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    // -------- Resize --------
    @PostMapping("/resize")
    public ResponseEntity<byte[]> resizeFile(
            @RequestParam MultipartFile file,
            @RequestParam(required = false) Integer width,
            @RequestParam(required = false) Integer height,
            @RequestParam(required = false) Integer scalePercent,
            @RequestParam(defaultValue = "true") boolean maintainAspect,
            @RequestParam(required = false) Integer quality,
            @RequestParam(required = false) String format
    ) throws IOException {
        byte[] image = imageService.resize(file.getBytes(), width, height, scalePercent, maintainAspect, quality, format);
        return buildResponse(image, format);
    }

    @GetMapping("/resize")
    public ResponseEntity<byte[]> resizeUrl(
            @RequestParam String url,
            @RequestParam(required = false) Integer width,
            @RequestParam(required = false) Integer height,
            @RequestParam(required = false) Integer scalePercent,
            @RequestParam(defaultValue = "true") boolean maintainAspect,
            @RequestParam(required = false) Integer quality,
            @RequestParam(required = false) String format
    ) throws IOException {
        byte[] image = imageService.resizeFromUrl(url, width, height, scalePercent, maintainAspect, quality, format);
        return buildResponse(image, format);
    }

    // -------- Compress --------
    @PostMapping("/compress")
    public ResponseEntity<byte[]> compressFile(
            @RequestParam MultipartFile file,
            @RequestParam(required = false) Integer quality,
            @RequestParam(required = false) Integer targetSize,
            @RequestParam(required = false) String format
    ) throws IOException {
        byte[] image = imageService.compress(file.getBytes(), quality, targetSize, format);
        return buildResponse(image, format);
    }

    @GetMapping("/compress")
    public ResponseEntity<byte[]> compressUrl(
            @RequestParam String url,
            @RequestParam(required = false) Integer quality,
            @RequestParam(required = false) Integer targetSize,
            @RequestParam(required = false) String format
    ) throws IOException {
        byte[] image = imageService.compressFromUrl(url, quality, targetSize, format);
        return buildResponse(image, format);
    }

    // -------- Convert --------
    @PostMapping("/convert")
    public ResponseEntity<byte[]> convertFile(
            @RequestParam MultipartFile file,
            @RequestParam String format
    ) throws IOException {
        byte[] image = imageService.convert(file.getBytes(), format);
        return buildResponse(image, format);
    }

    @GetMapping("/convert")
    public ResponseEntity<byte[]> convertUrl(
            @RequestParam String url,
            @RequestParam String format
    ) throws IOException {
        byte[] image = imageService.convertFromUrl(url, format);
        return buildResponse(image, format);
    }

    // -------- Helper --------
    private ResponseEntity<byte[]> buildResponse(byte[] image, String format) {
        String fileExt = (format != null && !format.isEmpty()) ? format.toLowerCase() : "png";

        MediaType mediaType;
        switch (fileExt) {
            case "jpg":
            case "jpeg": mediaType = MediaType.IMAGE_JPEG; break;
            case "png":  mediaType = MediaType.IMAGE_PNG; break;
            case "gif":  mediaType = MediaType.IMAGE_GIF; break;
            case "bmp":  mediaType = MediaType.valueOf("image/bmp"); break;
            case "webp": mediaType = MediaType.valueOf("image/webp"); break;
            default:     mediaType = MediaType.APPLICATION_OCTET_STREAM; // fallback
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=result." + fileExt)
                .contentType(mediaType)
                .body(image);
    }



}
