package com.example.demo.service;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.demo.entity.User;

public interface UserService {

    User login(String username, String password);

    User get(String username);

    User findByEmail(String email);

    Optional<User> findById(Integer id);

    Page<User> findAll(Pageable pageable);

    Page<User> search(String keyword, Pageable pageable);

    User save(User user);

    void deleteById(Integer id);

    boolean register(String username, String password, String email, String fullname, String phone);

    OtpStatus verifyOtp(String email, String otp);

    OtpStatus resendOtp(String email);

    boolean checkExistEmail(String email);

    boolean checkExistUsername(String username);

    boolean checkExistPhone(String phone);

    boolean checkExistUsernameExceptUser(String username, Integer id);

    boolean checkExistEmailExceptUser(String email, Integer id);

    boolean checkExistPhoneExceptUser(String phone, Integer id);

    long count();
}
