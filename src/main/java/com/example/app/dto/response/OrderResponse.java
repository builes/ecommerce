package com.example.app.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

public record OrderResponse(
        Long id,
        Long userId,
        String username,
        Set<OrderItemResponse> items,
        BigDecimal total,
        LocalDate orderDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public record OrderItemResponse(
            Long id,
            Long productId,
            String productName,
            Integer quantity,
            BigDecimal price
    ) {}
}
