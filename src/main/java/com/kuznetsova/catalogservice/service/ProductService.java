package com.kuznetsova.catalogservice.service;

import com.kuznetsova.catalogservice.web.ProductInfoDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductService {
    Optional<ProductInfoDto> getProductById(Long id);
    List<ProductInfoDto> getProductsByIds(Collection<Long> ids);
    Page<ProductInfoDto> searchProducts(String title, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
    void reserveStock(Long productId, int quantity);
}
