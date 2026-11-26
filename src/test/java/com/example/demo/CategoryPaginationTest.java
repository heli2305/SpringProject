package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.example.demo.entity.Category;
import com.example.demo.service.ICategoryService;

@SpringBootTest
class CategoryPaginationTest {

    @Autowired
    private ICategoryService categoryService;

    @Test
    void testPaginationAndSearchByNameContaining() {
        Page<Category> firstPage = categoryService.findAll(PageRequest.of(0, 3, Sort.by("name").ascending()));
        assertThat(firstPage.getTotalElements()).isGreaterThanOrEqualTo(9);
        assertThat(firstPage.getContent()).hasSize(3);
        assertThat(firstPage.getTotalPages()).isGreaterThanOrEqualTo(3);

        Page<Category> searchResult = categoryService.findByNameContaining(
                "Laptop", PageRequest.of(0, 3, Sort.by("name").ascending()));
        assertThat(searchResult.getTotalElements()).isEqualTo(1);
        assertThat(searchResult.getContent().get(0).getName()).isEqualTo("Laptop");
    }
}
