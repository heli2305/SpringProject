package com.example.demo.config;

import java.sql.Date;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.example.demo.entity.Category;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.util.Constant;
import com.example.demo.util.PasswordUtil;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public DataInitializer(UserRepository userRepository, CategoryRepository categoryRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUserName("admin")) {
            User admin = new User(
                    "admin@gmail.com",
                    "admin",
                    "Quản trị viên",
                    PasswordUtil.hashPassword("123"),
                    "avata.png",
                    Constant.ROLE_ADMIN,
                    "0987654321",
                    new Date(System.currentTimeMillis()));
            admin.setStatus(1);
            userRepository.save(admin);
        }

        if (categoryRepository.count() == 0) {
            List<Category> defaults = List.of(
                    new Category(null, "Điện thoại", "https://placehold.co/200x120/4e73df/ffffff?text=Dien+Thoai", 1),
                    new Category(null, "Laptop", "https://placehold.co/200x120/1cc88a/ffffff?text=Laptop", 1),
                    new Category(null, "Máy tính bảng", "https://placehold.co/200x120/36b9cc/ffffff?text=Tablet", 1),
                    new Category(null, "Tai nghe", "https://placehold.co/200x120/f6c23e/ffffff?text=Tai+Nghe", 1),
                    new Category(null, "Đồng hồ thông minh", "https://placehold.co/200x120/e74a3b/ffffff?text=Smartwatch", 1),
                    new Category(null, "Phụ kiện", "https://placehold.co/200x120/858796/ffffff?text=Phu+Kien", 1),
                    new Category(null, "Màn hình", "https://placehold.co/200x120/5a5c69/ffffff?text=Man+Hinh", 1),
                    new Category(null, "Bàn phím cơ", "https://placehold.co/200x120/2e59d9/ffffff?text=Ban+Phim", 1),
                    new Category(null, "Chuột không dây", "https://placehold.co/200x120/17a673/ffffff?text=Chuot", 0));
            categoryRepository.saveAll(defaults);
        }
    }
}
