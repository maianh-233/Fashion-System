package com.fashionsystem.fashion_system.content;

import com.fashionsystem.fashion_system.content.ContentDtos.UploadedImage;
import com.fashionsystem.fashion_system.exception.BusinessException;
import com.fashionsystem.fashion_system.filestorage.StorageService;
import com.fashionsystem.fashion_system.filestorage.StorageUploadResult;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Upload ảnh cho banner / giao diện trước khi lưu form. Ảnh tải lên mà form không lưu sẽ thành ảnh mồ côi trên kho
 * lưu trữ — chấp nhận ở Phase 1; ảnh bị thay hoặc nội dung bị xóa thì được dọn sau commit.
 */
@Component
@RequiredArgsConstructor
class ContentImages {
    /** Tiền tố public id do CloudinaryStorageService sinh ra ("fashion-system/" + thư mục). */
    static final String FOLDER_PREFIX = "fashion-system/cms/";
    private static final Map<String, String> FOLDERS = Map.of("BANNER", "cms/banners", "THEME", "cms/themes",
            "ARTICLE", "cms/articles");

    private final StorageService storage;

    UploadedImage upload(String kind, MultipartFile file) {
        String folder = FOLDERS.get(kind == null ? "" : kind.trim().toUpperCase());
        if (folder == null) throw BusinessException.badRequest("Loại ảnh không hợp lệ");
        StorageUploadResult result = storage.uploadImage(file, folder);
        return new UploadedImage(result.secureUrl(), result.publicId());
    }
}
