package com.fashionsystem.fashion_system.helper.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.fashionsystem.fashion_system.config.StorageProperties;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.unit.DataSize;

class StorageHelperTest {
    private Cloudinary cloudinary;
    private Uploader uploader;
    private StorageHelper helper;

    @BeforeEach
    void setUp() {
        cloudinary = mock(Cloudinary.class);
        uploader = mock(Uploader.class);
        when(cloudinary.uploader()).thenReturn(uploader);
        StorageProperties properties = new StorageProperties();
        properties.setMaxFileSize(DataSize.ofMegabytes(2));
        helper = new StorageHelper(cloudinary, properties);
    }

    @Test
    void uploadsValidImageAndMapsMetadata() throws Exception {
        when(uploader.upload(any(byte[].class), anyMap())).thenReturn(Map.of(
                "public_id", "products/photo", "url", "http://cdn/photo.jpg",
                "secure_url", "https://cdn/photo.jpg", "resource_type", "image", "format", "jpg",
                "bytes", 3L, "width", 120, "height", 80, "folder", "products"));

        StorageUploadResult result = helper.upload(file("photo.jpg", "image/jpeg"), "products");

        assertThat(result.publicId()).isEqualTo("products/photo");
        assertThat(result.resourceType()).isEqualTo("image");
        assertThat(result.width()).isEqualTo(120);
        assertThat(result.folder()).isEqualTo("products");
    }

    @Test
    void uploadsValidVideoAndRawFile() throws Exception {
        when(uploader.upload(any(byte[].class), anyMap())).thenReturn(Map.of("public_id", "asset"));

        List<StorageUploadResult> results = helper.uploadMultiple(List.of(
                file("clip.mp4", "video/mp4"), file("report.pdf", "application/pdf")), "documents");

        assertThat(results).hasSize(2);
        verify(uploader, org.mockito.Mockito.times(2)).upload(any(byte[].class), anyMap());
    }

    @Test
    void rejectsNullEmptyInvalidAndOversizedFiles() {
        assertThatThrownBy(() -> helper.upload(null)).isInstanceOf(InvalidFileException.class);
        assertThatThrownBy(() -> helper.upload(new MockMultipartFile("file", "x.png", "image/png", new byte[0])))
                .isInstanceOf(InvalidFileException.class);
        assertThatThrownBy(() -> helper.upload(file("script.exe", "application/octet-stream")))
                .isInstanceOf(InvalidFileException.class);
        byte[] tooLarge = new byte[(int) DataSize.ofMegabytes(2).toBytes() + 1];
        assertThatThrownBy(() -> helper.upload(new MockMultipartFile("file", "large.jpg", "image/jpeg", tooLarge)))
                .isInstanceOf(InvalidFileException.class);
    }

    @Test
    void wrapsUploadProviderException() throws Exception {
        when(uploader.upload(any(byte[].class), anyMap())).thenThrow(new IOException("provider details"));
        assertThatThrownBy(() -> helper.upload(file("photo.png", "image/png")))
                .isInstanceOf(StorageException.class)
                .hasMessage("Storage upload failed");
    }

    @Test
    void deletesByPublicIdAndResourceType() throws Exception {
        when(uploader.destroy(any(String.class), anyMap())).thenReturn(Map.of("result", "ok"));
        helper.delete("documents/report", ResourceType.RAW);
        verify(uploader).destroy(any(String.class), anyMap());
    }

    private MockMultipartFile file(String name, String contentType) {
        return new MockMultipartFile("file", name, contentType, new byte[] {1, 2, 3});
    }
}
