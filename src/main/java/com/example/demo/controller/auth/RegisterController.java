package com.example.demo.controller.auth;

import java.util.regex.Pattern;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.service.UserService;
import com.example.demo.util.AuthHelper;
import com.example.demo.util.Constant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class RegisterController {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UserService userService;

    public RegisterController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerForm(HttpServletRequest req) {
        if (AuthHelper.isAuthenticatedOrRestored(req, userService)) {
            return "redirect:/waiting";
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String handleRegister(
            @RequestParam(name = "username", required = false) String rawUsername,
            @RequestParam(name = "password", required = false) String password,
            @RequestParam(name = "repassword", required = false) String repassword,
            @RequestParam(name = "email", required = false) String rawEmail,
            @RequestParam(name = "fullname", required = false) String rawFullname,
            @RequestParam(name = "phone", required = false) String rawPhone,
            HttpServletRequest req,
            Model model) {

        String username = trim(rawUsername);
        String email = trim(rawEmail);
        String fullname = trim(rawFullname);
        String phone = trim(rawPhone);

        preserveFormFields(model, username, email, fullname, phone);

        if (username.isEmpty() || password == null || password.isEmpty()
                || repassword == null || repassword.isEmpty()
                || email.isEmpty() || fullname.isEmpty()) {
            model.addAttribute("alert", "Vui lòng nhập đầy đủ thông tin bắt buộc!");
            return "auth/register";
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            model.addAttribute("alert", "Định dạng email không hợp lệ!");
            return "auth/register";
        }

        if (!password.equals(repassword)) {
            model.addAttribute("alert", "Mật khẩu nhập lại không khớp!");
            return "auth/register";
        }

        if (password.length() < 6) {
            model.addAttribute("alert", "Mật khẩu phải có ít nhất 6 ký tự!");
            return "auth/register";
        }

        if (!phone.isEmpty() && !phone.matches("^[0-9]{9,11}$")) {
            model.addAttribute("alert", "Số điện thoại phải gồm 9-11 chữ số!");
            return "auth/register";
        }

        if (userService.checkExistEmail(email)) {
            model.addAttribute("alert", "Email đã tồn tại!");
            return "auth/register";
        }

        if (userService.checkExistUsername(username)) {
            model.addAttribute("alert", "Tài khoản đã tồn tại!");
            return "auth/register";
        }

        if (!phone.isEmpty() && userService.checkExistPhone(phone)) {
            model.addAttribute("alert", "Số điện thoại đã tồn tại!");
            return "auth/register";
        }

        boolean created = userService.register(username, password, email, fullname, phone.isEmpty() ? null : phone);
        if (created) {
            HttpSession session = req.getSession(true);
            session.setAttribute(Constant.SESSION_PENDING_EMAIL, email);
            session.setAttribute(Constant.SESSION_SUCCESS,
                    "Đăng ký thành công! Mã OTP đã được gửi tới email của bạn.");
            return "redirect:/verify-otp";
        }

        model.addAttribute("alert", "Không thể tạo tài khoản hoặc gửi email OTP. Vui lòng kiểm tra cấu hình SMTP và thử lại!");
        return "auth/register";
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private void preserveFormFields(Model model, String username, String email, String fullname, String phone) {
        model.addAttribute("username", username);
        model.addAttribute("email", email);
        model.addAttribute("fullname", fullname);
        model.addAttribute("phone", phone);
    }
}
