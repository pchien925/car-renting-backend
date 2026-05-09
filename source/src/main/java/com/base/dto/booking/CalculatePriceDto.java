package com.base.dto.booking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalculatePriceDto {
    private Long carId;
    private Long totalDays;
    private BigDecimal dailyRate;
    private BigDecimal totalAmount;        // Giá gốc
    private BigDecimal discountAmount;     // Tiền giảm (nếu có coupon)
    private BigDecimal finalAmount;        // Giá cuối (totalAmount - discountAmount)
    private BigDecimal depositAmount;      // Tiền cọc
    private String couponCode;             // Mã coupon áp dụng (nếu có)
    private String promotionName;          // Tên chương trình (nếu áp dụng coupon)
}

