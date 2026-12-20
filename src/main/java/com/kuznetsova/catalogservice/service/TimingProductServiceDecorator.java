package com.kuznetsova.catalogservice.service;

import com.kuznetsova.catalogservice.domain.Product;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Primary
public class TimingProductServiceDecorator implements ProductService {

    private final ProductService delegate;

    public TimingProductServiceDecorator(@Qualifier("productServiceImpl") ProductService delegate) {
        this.delegate = delegate;
    }

    @Override
    public Optional<Product> findById(Long id) {
        long start = System.nanoTime();
        Optional<Product> result = delegate.findById(id);
        long durationMs = (System.nanoTime() - start) / 1_000_000;
        System.out.println("[DECORATOR LOG] Поиск по ID занял: " + durationMs + " мс");
        return result;
    }

    @Override
    public Page<Product> searchProducts(String title, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        long start = System.nanoTime();
        Page<Product> result = delegate.searchProducts(title, categoryId, minPrice, maxPrice, pageable);
        long durationMs = (System.nanoTime() - start) / 1_000_000;
        System.out.println("[DECORATOR LOG] Поиск (всего найдено: " + result.getTotalElements() + " шт.) занял: " + durationMs + " мс");
        return result;
    }
}
