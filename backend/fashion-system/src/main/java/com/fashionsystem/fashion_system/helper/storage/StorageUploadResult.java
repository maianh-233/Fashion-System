package com.fashionsystem.fashion_system.helper.storage;

/** Provider-neutral metadata returned by a storage upload. */
public record StorageUploadResult(
        String publicId,
        String url,
        String secureUrl,
        String resourceType,
        String format,
        Long size,
        Integer width,
        Integer height,
        String folder) {
}
