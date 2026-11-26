package com.example.demo.service;

import com.example.demo.entity.User;

public interface UserService {

    User login(String username, String password);

    User get(String username);

    User findByEmail(String email);

    boolean register(String username, String password, String email, String fullname, String phone);

    OtpStatus verifyOtp(String email, String otp);

    OtpStatus resendOtp(String email);

    boolean checkExistEmail(String email);

    boolean checkExistUsername(String username);

    boolean checkExistPhone(String phone);

    long count();
}
