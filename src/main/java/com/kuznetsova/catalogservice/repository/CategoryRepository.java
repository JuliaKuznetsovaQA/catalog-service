package com.kuznetsova.catalogservice.repository;

import com.kuznetsova.catalogservice.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
