package com.example.demo.util;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class AuthHelper {

    private AuthHelper() {
    }

    public static boolean isAuthenticatedOrRestored(HttpServletRequest req, UserService userService) {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(Constant.SESSION_ACCOUNT) != null) {
            return true;
        }

        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return false;
        }

        for (Cookie cookie : cookies) {
            if (Constant.COOKIE_REMEMBER.equals(cookie.getName())) {
                String username = cookie.getValue();
                if (username != null && !username.isBlank()) {
                    User user = userService.get(username.trim());
                    if (user != null && user.getStatus() == 1) {
                        req.getSession(true).setAttribute(Constant.SESSION_ACCOUNT, user);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static String resolveCookiePath(HttpServletRequest req) {
        String contextPath = req.getContextPath();
        return (contextPath == null || contextPath.isEmpty()) ? "/" : contextPath;
    }
}
