package com.example.demo.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.util.AuthHelper;
import com.example.demo.util.Constant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    private final UserService userService;

    public AdminAuthInterceptor(UserService userService) {
        this.userService = userService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (!AuthHelper.isAuthenticatedOrRestored(request, userService)) {
            HttpSession session = request.getSession(true);
            session.setAttribute(Constant.SESSION_ALERT, "Vui lòng đăng nhập để truy cập trang quản trị!");
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute(Constant.SESSION_ACCOUNT) : null;
        if (user == null || user.getRoleid() != Constant.ROLE_ADMIN) {
            request.getSession(true).setAttribute(Constant.SESSION_ALERT,
                    "Bạn không có quyền truy cập khu vực quản trị!");
            response.sendRedirect(request.getContextPath() + "/");
            return false;
        }

        return true;
    }
}
