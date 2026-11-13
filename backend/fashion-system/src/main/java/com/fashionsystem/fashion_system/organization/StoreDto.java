package com.fashionsystem.fashion_system.organization;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO dùng để truyền dữ liệu của Store giữa các tầng ứng dụng mà không làm lộ trực tiếp entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreDto {
    private UUID id;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Size(max = 50)
    private String code;
    @NotBlank
    @Size(max = 255)
    private String name;
    private String address;
    @NotBlank
    @Size(max = 20)
    @Pattern(
            regexp = "^(?:\\+84|0)[\\s().-]*(?:2[\\s().-]*\\d(?:[\\s().-]*\\d){8}|[35789][\\s().-]*\\d(?:[\\s().-]*\\d){7})$",
            message = "Số điện thoại cửa hàng không đúng định dạng Việt Nam")
    private String phone;
    @NotNull
    @DecimalMin("-90.0") @DecimalMax("90.0")
    @Digits(integer = 2, fraction = 6)
    private BigDecimal latitude;
    @NotNull
    @DecimalMin("-180.0") @DecimalMax("180.0")
    @Digits(integer = 3, fraction = 6)
    private BigDecimal longitude;
    private Boolean active;
    /** Giờ mở cửa hiển thị cho khách. */
    @Size(max = 100)
    private String openingHours;
    /** Ảnh cửa hàng; chỉ đổi qua API tải ảnh. */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String imageUrl;
    /** Dịch vụ tại cửa hàng (tối đa 8, mỗi dịch vụ tối đa 50 ký tự). */
    @Size(max = 8, message = "Tối đa 8 dịch vụ")
    private List<@Size(max = 50, message = "Tên dịch vụ tối đa 50 ký tự") String> services;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
