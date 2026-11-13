package com.fashionsystem.fashion_system.inventory;

import java.util.UUID;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class biểu diễn khóa chính kép của entity {@link InventoryBalance}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class InventoryBalanceId implements Serializable {
    /** Phiên bản dùng để kiểm soát quá trình tuần tự hóa khóa chính. */
    private static final long serialVersionUID = 1L;

    /** Lưu thành phần store id của khóa chính. */
    private UUID storeId;

    /** Lưu thành phần product variant id của khóa chính. */
    private UUID productVariantId;

}
