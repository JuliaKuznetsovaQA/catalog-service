package com.kuznetsova.catalogservice.service;

import com.kuznetsova.catalogservice.web.ProductInfoDto;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
@Primary
public class TimingProductServiceDecorator implements ProductService {

    private final ProductService delegate;

    public TimingProductServiceDecorator(@Qualifier("productServiceImpl") ProductService delegate) {
        this.delegate = delegate;
    }

    @Override
    public Optional<ProductInfoDto> getProductById(Long id) {
        return delegate.getProductById(id);
    }

    @Override
    public List<ProductInfoDto> getProductsByIds(Collection<Long> ids) {
        return delegate.getProductsByIds(ids);
    }

    @Override
    public Page<ProductInfoDto> searchProducts(String title, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        long start = System.nanoTime();
        Page<ProductInfoDto> result = delegate.searchProducts(title, categoryId, minPrice, maxPrice, pageable);
        long durationMs = (System.nanoTime() - start) / 1_000_000;
        System.out.println("[CATALOG DECORATOR] Поиск (всего найдено: " + result.getTotalElements() + " шт.) занял: " + durationMs + " мс");
        return result;
    }

    @Override
    public void reserveStock(Long productId, int quantity) {
        delegate.reserveStock(productId, quantity);
    }
}
