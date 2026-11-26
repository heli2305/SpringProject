package com.example.demo.config;

import org.sitemesh.builder.SiteMeshFilterBuilder;
import org.sitemesh.config.ConfigurableSiteMeshFilter;

public class CustomSiteMeshFilter extends ConfigurableSiteMeshFilter {

    @Override
    protected void applyCustomConfiguration(SiteMeshFilterBuilder builder) {
        builder.addDecoratorPath("/*", "web.jsp")
                .addDecoratorPath("/admin", "admin.jsp")
                .addDecoratorPath("/admin/*", "admin.jsp")
                .addDecoratorPath("/login*", "login.jsp")
                .addDecoratorPath("/register*", "login.jsp")
                .addDecoratorPath("/verify-otp*", "login.jsp")
                .addDecoratorPath("/resend-otp*", "login.jsp")
                .addExcludedPath("/static/*")
                .addExcludedPath("/static/**")
                .addExcludedPath("/image*")
                .addExcludedPath("/api/*")
                .addExcludedPath("/api/**")
                .addExcludedPath("/h2-console/*")
                .addExcludedPath("/h2-console/**");
    }
}
