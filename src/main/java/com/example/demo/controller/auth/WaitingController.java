package com.example.demo.controller.auth;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.entity.User;
import com.example.demo.util.Constant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class WaitingController {

    @GetMapping("/waiting")
    public String waiting(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(Constant.SESSION_ACCOUNT) != null) {
            User user = (User) session.getAttribute(Constant.SESSION_ACCOUNT);
            if (user.getRoleid() == Constant.ROLE_ADMIN) {
                return "redirect:/admin/home";
            }
            return "redirect:/";
        }
        return "redirect:/login";
    }
}
