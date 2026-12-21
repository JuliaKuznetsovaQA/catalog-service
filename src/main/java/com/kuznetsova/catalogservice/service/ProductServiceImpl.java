package com.kuznetsova.catalogservice.service;

import com.kuznetsova.catalogservice.domain.Product;
import com.kuznetsova.catalogservice.repository.ProductRepository;
import com.kuznetsova.catalogservice.web.ProductInfoDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductInfoDto> getProductById(Long id) {
        return productRepository.findWithCategoryById(id).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductInfoDto> getProductsByIds(Collection<Long> ids) {
        return productRepository.findAllByIdIn(ids).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductInfoDto> searchProducts(String title, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return productRepository.searchProducts(title, categoryId, minPrice, maxPrice, pageable)
                .map(this::toDto);
    }

    @Override
    @Transactional
    public void reserveStock(Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество для списания должно быть больше 0");
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Товар с ID " + productId + " не найден"));

        if (product.getStockQuantity() < quantity) {
            throw new IllegalStateException("Недостаточно товара '" + product.getTitle() +
                    "' на складе. Доступно: " + product.getStockQuantity());
        }

        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);
    }

    private ProductInfoDto toDto(Product p) {
        return new ProductInfoDto(
                p.getId(),
                p.getTitle(),
                p.getDescription(),
                p.getPrice(),
                p.getStockQuantity(),
                p.getCategory() != null ? p.getCategory().getName() : null
        );
    }
}
