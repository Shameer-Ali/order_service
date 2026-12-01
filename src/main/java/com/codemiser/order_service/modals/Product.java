package com.codemiser.order_service.modals;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@ToString
@Component
public class Product {
    Integer productId;

    String name;

    String description;

    BigDecimal price;

    String imageName;

    private byte[] image;

    String imageType;

    private void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    private void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    LocalDateTime createdAt;

    LocalDateTime updatedAt;

    private Integer stockAvailable;
}
