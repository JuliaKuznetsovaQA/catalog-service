package com.kuznetsova.catalogservice.web;

import java.math.BigDecimal;

public record ProductInfoDto(
        Long id,
        String title,
        String description,
        BigDecimal price,
        int stockQuantity,
        String categoryName
) {}
