package com.example.app.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

public record OrderRequest(
        @NotNull Long userId,
        @NotEmpty @Valid Set<OrderItemRequest> items
) {

    public record OrderItemRequest(
            @NotNull Long productId,
            @NotNull Integer quantity
    ) {}
}
