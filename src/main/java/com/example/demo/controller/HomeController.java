package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.service.ICategoryService;
import com.example.demo.service.UserService;
import com.example.demo.util.AuthHelper;
import com.example.demo.util.Constant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private final ICategoryService categoryService;
    private final UserService userService;

    public HomeController(ICategoryService categoryService, UserService userService) {
        this.categoryService = categoryService;
        this.userService = userService;
    }

    @GetMapping({ "/", "/home" })
    public String home(HttpServletRequest request, Model model) {
        AuthHelper.isAuthenticatedOrRestored(request, userService);

        HttpSession session = request.getSession(false);
        if (session != null) {
            Object alert = session.getAttribute(Constant.SESSION_ALERT);
            if (alert != null) {
                model.addAttribute("alert", alert);
                session.removeAttribute(Constant.SESSION_ALERT);
            }
            Object success = session.getAttribute(Constant.SESSION_SUCCESS);
            if (success != null) {
                model.addAttribute("success", success);
                session.removeAttribute(Constant.SESSION_SUCCESS);
            }
        }

        model.addAttribute("categories", categoryService.findAll());
        return "web/home";
    }

    @GetMapping("/admin")
    public String adminRoot() {
        return "redirect:/admin/home";
    }

    @GetMapping("/admin/home")
    public String adminHome(Model model) {
        model.addAttribute("totalCategories", categoryService.count());
        model.addAttribute("totalUsers", userService.count());
        return "admin/home";
    }
}
