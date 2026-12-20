package com.kuznetsova.catalogservice.web;

import java.math.BigDecimal;

public record ProductInfoDto(Long id, String title, BigDecimal price, int stockQuantity) {}
