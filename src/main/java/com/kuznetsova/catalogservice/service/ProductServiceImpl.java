package com.kuznetsova.catalogservice.service;

import com.kuznetsova.catalogservice.domain.Product;
import com.kuznetsova.catalogservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public Page<Product> searchProducts(String title, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        if ((title == null || title.isBlank()) && categoryId == null && minPrice != null && maxPrice != null) {
            return productRepository.findByPriceBetween(minPrice, maxPrice, pageable);
        }
        return productRepository.searchProducts(title, categoryId, minPrice, maxPrice, pageable);
    }
}
