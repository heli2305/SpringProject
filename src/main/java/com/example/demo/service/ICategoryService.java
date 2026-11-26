package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.demo.entity.Category;

public interface ICategoryService {

    List<Category> findAll();

    Page<Category> findAll(Pageable pageable);

    Page<Category> findByNameContaining(String keyword, Pageable pageable);

    Optional<Category> findById(Integer id);

    Category save(Category entity);

    void deleteById(Integer id);

    long count();
}
