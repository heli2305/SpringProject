package com.example.demo.controller.auth;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.service.OtpStatus;
import com.example.demo.service.UserService;
import com.example.demo.util.AuthHelper;
import com.example.demo.util.Constant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class VerifyOtpController {

    private final UserService userService;

    public VerifyOtpController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/verify-otp")
    public String verifyOtpForm(
            @RequestParam(name = "email", required = false) String emailParam,
            HttpServletRequest req,
            Model model) {
        if (AuthHelper.isAuthenticatedOrRestored(req, userService)) {
            return "redirect:/waiting";
        }

        HttpSession session = req.getSession(false);
        String email = resolveEmail(emailParam, session);
        if (session != null) {
            Object successMsg = session.getAttribute(Constant.SESSION_SUCCESS);
            if (successMsg != null) {
                model.addAttribute("success", successMsg);
                session.removeAttribute(Constant.SESSION_SUCCESS);
            }
        }
        model.addAttribute("email", email);
        return "auth/verify-otp";
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(
            @RequestParam(name = "email", required = false) String emailParam,
            @RequestParam(name = "otp", required = false) String otp,
            HttpServletRequest req,
            Model model) {

        HttpSession session = req.getSession(false);
        String email = resolveEmail(emailParam, session);
        model.addAttribute("email", email);

        if (email.isEmpty()) {
            model.addAttribute("alert", "Vui lòng nhập email đã đăng ký!");
            return "auth/verify-otp";
        }
        if (otp == null || otp.trim().isEmpty()) {
            model.addAttribute("alert", "Vui lòng nhập mã OTP!");
            return "auth/verify-otp";
        }

        OtpStatus status = userService.verifyOtp(email, otp);
        switch (status) {
            case SUCCESS -> {
                if (session != null) {
                    session.removeAttribute(Constant.SESSION_PENDING_EMAIL);
                }
                req.getSession(true).setAttribute(Constant.SESSION_SUCCESS,
                        "Kích hoạt tài khoản thành công! Vui lòng đăng nhập.");
                return "redirect:/login";
            }
            case ALREADY_ACTIVE -> {
                if (session != null) {
                    session.removeAttribute(Constant.SESSION_PENDING_EMAIL);
                }
                req.getSession(true).setAttribute(Constant.SESSION_SUCCESS,
                        "Tài khoản đã được kích hoạt trước đó. Vui lòng đăng nhập.");
                return "redirect:/login";
            }
            case USER_NOT_FOUND -> {
                model.addAttribute("alert", "Không tìm thấy tài khoản với email này!");
                return "auth/verify-otp";
            }
            case EXPIRED_OTP -> {
                model.addAttribute("alert", "Mã OTP đã hết hạn! Vui lòng gửi lại mã mới.");
                return "auth/verify-otp";
            }
            case INVALID_OTP -> {
                model.addAttribute("alert", "Mã OTP không chính xác!");
                return "auth/verify-otp";
            }
            default -> {
                model.addAttribute("alert", "Xác thực OTP thất bại!");
                return "auth/verify-otp";
            }
        }
    }

    @PostMapping("/resend-otp")
    public String resendOtp(
            @RequestParam(name = "email", required = false) String emailParam,
            HttpServletRequest req,
            Model model) {

        HttpSession session = req.getSession(false);
        String email = resolveEmail(emailParam, session);
        model.addAttribute("email", email);

        if (email.isEmpty()) {
            model.addAttribute("alert", "Vui lòng nhập email để gửi lại mã OTP!");
            return "auth/verify-otp";
        }

        req.getSession(true).setAttribute(Constant.SESSION_PENDING_EMAIL, email);
        OtpStatus status = userService.resendOtp(email);
        switch (status) {
            case SUCCESS -> {
                model.addAttribute("success", "Mã OTP mới đã được gửi tới email của bạn.");
                return "auth/verify-otp";
            }
            case ALREADY_ACTIVE -> {
                if (session != null) {
                    session.removeAttribute(Constant.SESSION_PENDING_EMAIL);
                }
                req.getSession(true).setAttribute(Constant.SESSION_SUCCESS,
                        "Tài khoản đã được kích hoạt trước đó. Vui lòng đăng nhập.");
                return "redirect:/login";
            }
            case USER_NOT_FOUND -> {
                model.addAttribute("alert", "Không tìm thấy tài khoản với email này!");
                return "auth/verify-otp";
            }
            default -> {
                model.addAttribute("alert",
                        "Không thể gửi lại email OTP. Vui lòng kiểm tra cấu hình SMTP hoặc thử lại sau!");
                return "auth/verify-otp";
            }
        }
    }

    private String resolveEmail(String emailParam, HttpSession session) {
        if (emailParam != null && !emailParam.trim().isEmpty()) {
            return emailParam.trim();
        }
        if (session != null) {
            Object pendingEmail = session.getAttribute(Constant.SESSION_PENDING_EMAIL);
            if (pendingEmail != null) {
                return pendingEmail.toString().trim();
            }
        }
        return "";
    }
}
