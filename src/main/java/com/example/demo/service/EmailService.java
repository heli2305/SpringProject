package com.example.demo.service;

public interface EmailService {

    void sendOtpEmail(String toEmail, String fullName, String otp);
}
