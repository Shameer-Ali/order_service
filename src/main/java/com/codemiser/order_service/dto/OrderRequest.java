package com.codemiser.order_service.dto;

import com.codemiser.order_service.modals.OrderItem;

import java.util.List;

public record OrderRequest(String customerName, String customerEmail, String phoneNumber, List<OrderItem> orderItems) {
}
