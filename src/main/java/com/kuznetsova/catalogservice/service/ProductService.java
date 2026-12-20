package com.kuznetsova.catalogservice.service;

import com.kuznetsova.catalogservice.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Optional;

public interface ProductService {
    Optional<Product> findById(Long id);
    Page<Product> searchProducts(String title, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
}
