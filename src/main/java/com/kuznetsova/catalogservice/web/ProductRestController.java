package com.kuznetsova.catalogservice.web;

import com.kuznetsova.catalogservice.repository.CategoryRepository;
import com.kuznetsova.catalogservice.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductRestController {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;

    // 1. Поиск и фильтрация с пагинацией: GET /api/v1/products?title=...&categoryId=...&page=0&size=20
    @GetMapping
    public Page<ProductInfoDto> searchProducts(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @PageableDefault(size = 20) Pageable pageable) {
        return productService.searchProducts(title, categoryId, minPrice, maxPrice, pageable);
    }

    // 2. Получить один товар по ID: GET /api/v1/products/5
    @GetMapping("/{id}")
    public ResponseEntity<ProductInfoDto> getProductById(@PathVariable Long id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 3. Получить список товаров для корзины: GET /api/v1/products/batch?ids=1,2,3
    @GetMapping("/batch")
    public List<ProductInfoDto> getProductsByIds(@RequestParam List<Long> ids) {
        return productService.getProductsByIds(ids);
    }

    // 4. Зарезервировать (списать) остаток товара: POST /api/v1/products/5/reserve
    @PostMapping("/{id}/reserve")
    public ResponseEntity<String> reserveStock(@PathVariable Long id,
                                               @RequestBody ReserveStockRequest request) {
        try {
            productService.reserveStock(id, request.quantity());
            return ResponseEntity.ok("Остаток успешно зарезервирован");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @GetMapping("/categories")
    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryDto(c.getId(), c.getName()))
                .toList();
    }
}
