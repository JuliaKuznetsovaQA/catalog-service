package com.kuznetsova.catalogservice.web;

import com.kuznetsova.catalogservice.domain.Category;
import com.kuznetsova.catalogservice.domain.Product;
import com.kuznetsova.catalogservice.repository.CategoryRepository;
import com.kuznetsova.catalogservice.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProductRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    private Product savedProduct;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();

        Category category = categoryRepository.save(new Category("Электроника"));
        savedProduct = productRepository.save(
                new Product("Ноутбук MacBook", "Для работы", new BigDecimal("150000.00"), 5, category)
        );
    }

    @Test
    void getProductById_shouldReturnProductJson() throws Exception {
        mockMvc.perform(get("/api/v1/products/{id}", savedProduct.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Ноутбук MacBook"))
                .andExpect(jsonPath("$.stockQuantity").value(5))
                .andExpect(jsonPath("$.categoryName").value("Электроника"));
    }

    @Test
    void reserveStock_shouldDecreaseStock_whenEnoughAvailable() throws Exception {
        mockMvc.perform(post("/api/v1/products/{id}/reserve", savedProduct.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 2}"))
                .andExpect(status().isOk());

        Product updated = productRepository.findById(savedProduct.getId()).orElseThrow();
        assertThat(updated.getStockQuantity()).isEqualTo(3);
    }

    @Test
    void reserveStock_shouldReturn409Conflict_whenNotEnoughStock() throws Exception {
        mockMvc.perform(post("/api/v1/products/{id}/reserve", savedProduct.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 10}"))
                .andExpect(status().isConflict());
    }
}
