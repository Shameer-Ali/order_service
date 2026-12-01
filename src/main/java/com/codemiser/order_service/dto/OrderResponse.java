package com.codemiser.order_service.dto;

import java.time.LocalDateTime;

public record OrderResponse(String orderNumber, LocalDateTime orderedTime) {
}
