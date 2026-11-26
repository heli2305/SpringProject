package com.example.demo.controller.auth;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.util.AuthHelper;
import com.example.demo.util.Constant;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    private final UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginForm(HttpServletRequest req, Model model) {
        if (AuthHelper.isAuthenticatedOrRestored(req, userService)) {
            return "redirect:/waiting";
        }
        HttpSession session = req.getSession(false);
        if (session != null) {
            Object successMsg = session.getAttribute(Constant.SESSION_SUCCESS);
            if (successMsg != null) {
                model.addAttribute("success", successMsg);
                session.removeAttribute(Constant.SESSION_SUCCESS);
            }
            Object alertMsg = session.getAttribute(Constant.SESSION_ALERT);
            if (alertMsg != null) {
                model.addAttribute("alert", alertMsg);
                session.removeAttribute(Constant.SESSION_ALERT);
            }
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String handleLogin(
            @RequestParam(name = "username", required = false) String username,
            @RequestParam(name = "password", required = false) String password,
            @RequestParam(name = "remember", required = false) String remember,
            HttpServletRequest req,
            HttpServletResponse resp,
            Model model) {

        if (username == null || password == null
                || username.trim().isEmpty() || password.isEmpty()) {
            model.addAttribute("alert", "Tài khoản hoặc mật khẩu không được rỗng");
            return "auth/login";
        }

        User user = userService.login(username.trim(), password);
        if (user == null) {
            model.addAttribute("username", username.trim());
            model.addAttribute("alert", "Tài khoản hoặc mật khẩu không đúng");
            return "auth/login";
        }

        if (user.getStatus() != 1) {
            HttpSession session = req.getSession(true);
            session.setAttribute(Constant.SESSION_PENDING_EMAIL, user.getEmail());
            model.addAttribute("username", username.trim());
            model.addAttribute("alert", "Tài khoản chưa được kích hoạt. Vui lòng xác thực mã OTP qua email.");
            model.addAttribute("needVerify", true);
            return "auth/login";
        }

        HttpSession session = req.getSession(true);
        session.setAttribute(Constant.SESSION_ACCOUNT, user);

        if ("on".equalsIgnoreCase(remember) || "true".equalsIgnoreCase(remember)) {
            saveRememberMe(req, resp, user.getUserName());
        }
        return "redirect:/waiting";
    }

    private void saveRememberMe(HttpServletRequest req, HttpServletResponse resp, String username) {
        Cookie cookie = new Cookie(Constant.COOKIE_REMEMBER, username);
        cookie.setMaxAge(Constant.COOKIE_REMEMBER_MAX_AGE);
        cookie.setPath(AuthHelper.resolveCookiePath(req));
        cookie.setHttpOnly(true);
        resp.addCookie(cookie);
    }
}
