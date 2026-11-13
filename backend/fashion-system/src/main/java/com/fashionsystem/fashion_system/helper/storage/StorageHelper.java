package com.fashionsystem.fashion_system.helper.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.fashionsystem.fashion_system.config.StorageProperties;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/** Generic Cloudinary adapter for images, videos and raw documents. */
@Component
public class StorageHelper {
    private static final Map<ResourceType, Set<String>> EXTENSIONS = Map.of(
            ResourceType.IMAGE, Set.of("jpg", "jpeg", "png", "webp", "gif"),
            ResourceType.VIDEO, Set.of("mp4", "mov", "webm"),
            ResourceType.RAW, Set.of("pdf", "doc", "docx", "xls", "xlsx", "csv", "zip"));
    private static final Map<ResourceType, Set<String>> MIME_TYPES = Map.of(
            ResourceType.IMAGE, Set.of("image/jpeg", "image/png", "image/webp", "image/gif"),
            ResourceType.VIDEO, Set.of("video/mp4", "video/quicktime", "video/webm"),
            ResourceType.RAW, Set.of(
                    "application/pdf", "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "application/vnd.ms-excel",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "text/csv", "application/csv", "application/zip", "application/x-zip-compressed"));

    private final Cloudinary cloudinary;
    private final StorageProperties properties;

    public StorageHelper(Cloudinary cloudinary, StorageProperties properties) {
        this.cloudinary = cloudinary;
        this.properties = properties;
    }

    public StorageUploadResult upload(MultipartFile file) {
        return upload(file, null);
    }

    public StorageUploadResult upload(MultipartFile file, String folder) {
        ValidatedFile validated = validate(file);
        String normalizedFolder = normalizeFolder(folder);
        Map<String, Object> options = new HashMap<>();
        options.put("resource_type", validated.resourceType().cloudinaryValue());
        options.put("use_filename", true);
        options.put("unique_filename", true);
        if (normalizedFolder != null) options.put("folder", normalizedFolder);
        try {
            Map<?, ?> response = cloudinary.uploader().upload(file.getBytes(), options);
            return mapResult(response, normalizedFolder);
        } catch (IOException | RuntimeException exception) {
            throw new StorageException("Storage upload failed", exception);
        }
    }

    public List<StorageUploadResult> uploadMultiple(List<MultipartFile> files, String folder) {
        if (files == null || files.isEmpty()) {
            throw new InvalidFileException("At least one file is required");
        }
        return files.stream().map(file -> upload(file, folder)).toList();
    }

    public void delete(String publicId, ResourceType resourceType) {
        if (!StringUtils.hasText(publicId)) throw new IllegalArgumentException("publicId is required");
        if (resourceType == null) throw new IllegalArgumentException("resourceType is required");
        try {
            cloudinary.uploader().destroy(publicId.trim(), ObjectUtils.asMap(
                    "resource_type", resourceType.cloudinaryValue(), "invalidate", true));
        } catch (IOException | RuntimeException exception) {
            throw new StorageException("Storage delete failed", exception);
        }
    }

    private ValidatedFile validate(MultipartFile file) {
        if (file == null) throw new InvalidFileException("File is required");
        if (file.isEmpty() || file.getSize() <= 0) throw new InvalidFileException("File must not be empty");
        if (properties.getMaxFileSize() == null || properties.getMaxFileSize().toBytes() <= 0) {
            throw new IllegalStateException("Storage max file size must be positive");
        }
        if (file.getSize() > properties.getMaxFileSize().toBytes()) {
            throw new InvalidFileException("File exceeds the configured size limit");
        }
        String extension = extension(file.getOriginalFilename());
        String mimeType = StringUtils.hasText(file.getContentType())
                ? file.getContentType().toLowerCase(Locale.ROOT).trim()
                : "";
        ResourceType resourceType = EXTENSIONS.entrySet().stream()
                .filter(entry -> entry.getValue().contains(extension))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new InvalidFileException("Unsupported file extension"));
        if (!MIME_TYPES.get(resourceType).contains(mimeType)) {
            throw new InvalidFileException("MIME type does not match the supported file type");
        }
        return new ValidatedFile(resourceType);
    }

    private String extension(String filename) {
        if (!StringUtils.hasText(filename)) throw new InvalidFileException("File name is required");
        String clean = StringUtils.cleanPath(filename.trim());
        int dot = clean.lastIndexOf('.');
        if (dot < 1 || dot == clean.length() - 1) throw new InvalidFileException("File extension is required");
        return clean.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private String normalizeFolder(String folder) {
        if (!StringUtils.hasText(folder)) return null;
        String normalized = folder.trim().replace('\\', '/').replaceAll("/{2,}", "/");
        normalized = normalized.replaceAll("^/+|/+$", "");
        if (!StringUtils.hasText(normalized) || normalized.contains("..")
                || !normalized.matches("[A-Za-z0-9_-]+(?:/[A-Za-z0-9_-]+)*")) {
            throw new IllegalArgumentException("Invalid storage folder");
        }
        return normalized;
    }

    private StorageUploadResult mapResult(Map<?, ?> response, String requestedFolder) {
        String publicId = stringValue(response.get("public_id"));
        String folder = stringValue(response.get("folder"));
        if (!StringUtils.hasText(folder)) folder = requestedFolder;
        return new StorageUploadResult(
                publicId,
                stringValue(response.get("url")),
                stringValue(response.get("secure_url")),
                stringValue(response.get("resource_type")),
                stringValue(response.get("format")),
                longValue(response.get("bytes")),
                integerValue(response.get("width")),
                integerValue(response.get("height")),
                folder);
    }

    private String stringValue(Object value) { return value == null ? null : value.toString(); }
    private Long longValue(Object value) { return value instanceof Number number ? number.longValue() : null; }
    private Integer integerValue(Object value) { return value instanceof Number number ? number.intValue() : null; }

    private record ValidatedFile(ResourceType resourceType) { }
}
