package com.kuznetsova.catalogservice.service;

import com.kuznetsova.catalogservice.domain.Category;
import com.kuznetsova.catalogservice.domain.Product;
import com.kuznetsova.catalogservice.repository.CategoryRepository;
import com.kuznetsova.catalogservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@Profile("!test")
@RequiredArgsConstructor
class CatalogDataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Value("${app.seed.products-count:100000}")
    private int productsCount;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            Category electronics = new Category("Электроника");
            Category books = new Category("Книги");
            Category clothes = new Category("Одежда");
            categoryRepository.saveAll(List.of(electronics, books, clothes));

            Product p1 = new Product("Ноутбук MacBook Pro", "Мощный ноутбук для разработки", new BigDecimal("185000.00"), 10, electronics);
            Product p2 = new Product("Смартфон iPhone 15", "Флагманский смартфон", new BigDecimal("95000.00"), 15, electronics);
            Product p3 = new Product("Наушники Sony WH-1000XM5", "С шумоподавлением", new BigDecimal("32000.00"), 25, electronics);
            Product p4 = new Product("Чистый код (Роберт Мартин)", "Классика программирования", new BigDecimal("1500.00"), 50, books);
            Product p5 = new Product("Худи Java Developer", "Тёплое худи с принтом", new BigDecimal("4500.00"), 30, clothes);
            productRepository.saveAll(List.of(p1, p2, p3, p4, p5));
        }

        if (productRepository.count() < productsCount) {
            System.out.println("Начинаем генерацию " + productsCount + " товаров...");
            List<Category> categories = categoryRepository.findAll();
            Random random = new Random();
            List<Product> batch = new ArrayList<>(10_000);

            for (int i = 1; i <= productsCount; i++) {
                Category randomCategory = categories.get(random.nextInt(categories.size()));
                BigDecimal randomPrice = BigDecimal.valueOf(500 + random.nextInt(199_500));
                int randomStock = 1 + random.nextInt(100);

                Product p = new Product(
                        "Товар №" + i + " (" + randomCategory.getName() + ")",
                        "Автоматически сгенерированное описание для тестирования индексов БД",
                        randomPrice,
                        randomStock,
                        randomCategory
                );
                batch.add(p);

                if (batch.size() == 10_000 || i == productsCount) {
                    productRepository.saveAll(batch);
                    batch.clear();
                }
            }
            System.out.println(productsCount + " товаров успешно загружены в БД!");
        }
    }
}
