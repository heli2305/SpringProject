package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.example.demo.entity.Category;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.util.Constant;

import jakarta.servlet.http.Cookie;

@SpringBootTest
class SecurityAndControllerMvcTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UserService userService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void unauthenticatedAccessToAdminRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/admin/home"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/admin/categories/searchpaginated"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void nonAdminUserBlockedFromAdminArea() throws Exception {
        User normalUser = new User();
        normalUser.setId(99);
        normalUser.setUserName("normal");
        normalUser.setRoleid(Constant.ROLE_USER);
        normalUser.setStatus(1);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute(Constant.SESSION_ACCOUNT, normalUser);

        mockMvc.perform(get("/admin/home").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void adminCanSearchAndPaginateCategoriesAndLogout() throws Exception {
        User admin = userService.login("admin", "123");
        assertThat(admin).isNotNull();

        MockHttpSession session = new MockHttpSession();
        session.setAttribute(Constant.SESSION_ACCOUNT, admin);

        MvcResult result = mockMvc.perform(get("/admin/categories/searchpaginated")
                        .param("name", "Lap")
                        .param("size", "3")
                        .param("page", "1")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/category/list"))
                .andExpect(model().attribute("name", "Lap"))
                .andExpect(model().attributeExists("categoryPage", "pageNumbers"))
                .andReturn();

        @SuppressWarnings("unchecked")
        Page<Category> page = (Page<Category>) result.getModelAndView().getModel().get("categoryPage");
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getName()).isEqualTo("Laptop");

        // Logout invalidates session and clears remember cookie
        MvcResult logoutResult = mockMvc.perform(get("/logout")
                        .session(session)
                        .cookie(new Cookie(Constant.COOKIE_REMEMBER, "admin")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andReturn();

        assertThat(session.isInvalid()).isTrue();
        Cookie cleared = logoutResult.getResponse().getCookie(Constant.COOKIE_REMEMBER);
        assertThat(cleared).isNotNull();
        assertThat(cleared.getMaxAge()).isZero();
    }

    @Test
    void loginWithAdminRedirectsToWaitingThenAdminHome() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .param("username", "admin")
                        .param("password", "123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/waiting"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();
        assertThat(session.getAttribute(Constant.SESSION_ACCOUNT)).isNotNull();

        mockMvc.perform(get("/waiting").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/home"));
    }
}
