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
        seedUserIfMissing("admin@gmail.com", "admin", "Quản trị viên", "123",
                "avata.png", Constant.ROLE_ADMIN, "0987654321", 1);
        seedUserIfMissing("manager1@gmail.com", "manager1", "Nguyễn Văn Quản Lý", "123456",
                null, Constant.ROLE_MANAGER, "0901111111", 1);
        seedUserIfMissing("user1@gmail.com", "user1", "Trần Thị An", "123456",
                null, Constant.ROLE_USER, "0902222222", 1);
        seedUserIfMissing("user2@gmail.com", "user2", "Lê Minh Bình", "123456",
                null, Constant.ROLE_USER, "0903333333", 1);
        seedUserIfMissing("user3@gmail.com", "user3", "Phạm Thu Cúc", "123456",
                null, Constant.ROLE_USER, "0904444444", 0);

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

    private void seedUserIfMissing(String email, String username, String fullName, String rawPassword,
                                   String avatar, int roleid, String phone, int status) {
        if (!userRepository.existsByUserName(username) && !userRepository.existsByEmail(email)) {
            User user = new User(
                    email,
                    username,
                    fullName,
                    PasswordUtil.hashPassword(rawPassword),
                    avatar,
                    roleid,
                    phone,
                    new Date(System.currentTimeMillis()));
            user.setStatus(status);
            userRepository.save(user);
        }
    }
}
