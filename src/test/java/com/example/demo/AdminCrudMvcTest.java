package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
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
import com.example.demo.repository.CategoryRepository;
import com.example.demo.service.UserService;
import com.example.demo.util.Constant;
import com.example.demo.util.PasswordUtil;

@SpringBootTest
class AdminCrudMvcTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UserService userService;

    @Autowired
    private CategoryRepository categoryRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    private MockHttpSession adminSession() {
        User admin = userService.login("admin", "123");
        assertThat(admin).isNotNull();
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(Constant.SESSION_ACCOUNT, admin);
        return session;
    }

    @Test
    void categoryCrudAndCaseInsensitiveSearchWorkForAdmin() throws Exception {
        MockHttpSession session = adminSession();

        // Case-insensitive search
        MvcResult searchResult = mockMvc.perform(get("/admin/categories/searchpaginated")
                        .param("name", "laptop")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/category/list"))
                .andReturn();

        @SuppressWarnings("unchecked")
        Page<Category> found = (Page<Category>) searchResult.getModelAndView().getModel().get("categoryPage");
        assertThat(found.getTotalElements()).isEqualTo(1);
        assertThat(found.getContent().get(0).getName()).isEqualTo("Laptop");

        // Validation error on blank name
        mockMvc.perform(multipart("/admin/categories/saveOrUpdate")
                        .param("name", "   ")
                        .param("status", "1")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/category/addOrEdit"))
                .andExpect(model().attributeExists("alert"));

        // Create category
        mockMvc.perform(multipart("/admin/categories/saveOrUpdate")
                        .param("name", "Loa Bluetooth")
                        .param("images", "https://example.com/speaker.png")
                        .param("status", "1")
                        .session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categories/searchpaginated"))
                .andExpect(flash().attributeExists("message"));

        Category created = categoryRepository.findByNameContainingIgnoreCase("Loa Bluetooth",
                org.springframework.data.domain.Pageable.unpaged()).getContent().get(0);

        // Edit form loads created category
        mockMvc.perform(get("/admin/categories/edit/" + created.getId()).session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/category/addOrEdit"))
                .andExpect(model().attribute("isEdit", true));

        // Update category
        mockMvc.perform(multipart("/admin/categories/saveOrUpdate")
                        .param("id", String.valueOf(created.getId()))
                        .param("name", "Loa Không Dây")
                        .param("status", "0")
                        .session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categories/searchpaginated"));

        Category updated = categoryRepository.findById(created.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("Loa Không Dây");
        assertThat(updated.getStatus()).isEqualTo(0);

        // Delete category
        mockMvc.perform(get("/admin/categories/delete/" + created.getId()).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categories/searchpaginated"));

        assertThat(categoryRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void userAdminAccessIsProtected() throws Exception {
        mockMvc.perform(get("/admin/users/searchpaginated"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        User normalUser = userService.get("user1");
        assertThat(normalUser).isNotNull();
        MockHttpSession userSession = new MockHttpSession();
        userSession.setAttribute(Constant.SESSION_ACCOUNT, normalUser);

        mockMvc.perform(get("/admin/users/searchpaginated").session(userSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void userCrudSearchPaginationAndSelfProtectionWork() throws Exception {
        MockHttpSession session = adminSession();

        // Default page size is 5
        MvcResult listResult = mockMvc.perform(get("/admin/users/searchpaginated").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user/list"))
                .andExpect(model().attributeExists("userPage", "pageNumbers"))
                .andReturn();

        @SuppressWarnings("unchecked")
        Page<User> defaultPage = (Page<User>) listResult.getModelAndView().getModel().get("userPage");
        assertThat(defaultPage.getSize()).isEqualTo(5);
        assertThat(defaultPage.getTotalElements()).isGreaterThanOrEqualTo(5);

        // Search by keyword across fullName / email / userName
        MvcResult searchResult = mockMvc.perform(get("/admin/users/searchpaginated")
                        .param("keyword", "manager1")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("keyword", "manager1"))
                .andReturn();

        @SuppressWarnings("unchecked")
        Page<User> searched = (Page<User>) searchResult.getModelAndView().getModel().get("userPage");
        assertThat(searched.getTotalElements()).isEqualTo(1);
        assertThat(searched.getContent().get(0).getUserName()).isEqualTo("manager1");

        // Create new user
        mockMvc.perform(multipart("/admin/users/saveOrUpdate")
                        .param("userName", "crud_user")
                        .param("fullName", "Nguyễn CRUD")
                        .param("email", "crud_user@example.com")
                        .param("phone", "0919998887")
                        .param("passWord", "pass1234")
                        .param("roleid", "2")
                        .param("status", "1")
                        .session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users/searchpaginated"))
                .andExpect(flash().attributeExists("message"));

        User created = userService.get("crud_user");
        assertThat(created).isNotNull();
        assertThat(PasswordUtil.verifyPassword("pass1234", created.getPassWord())).isTrue();
        assertThat(created.getRoleid()).isEqualTo(Constant.ROLE_MANAGER);

        // Duplicate username is rejected
        mockMvc.perform(multipart("/admin/users/saveOrUpdate")
                        .param("userName", "crud_user")
                        .param("fullName", "Another")
                        .param("email", "unique_mail@example.com")
                        .param("passWord", "pass1234")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user/addOrEdit"))
                .andExpect(model().attributeExists("alert"));

        // Edit keeping password blank preserves old BCrypt hash
        String oldHash = created.getPassWord();
        mockMvc.perform(multipart("/admin/users/saveOrUpdate")
                        .param("id", String.valueOf(created.getId()))
                        .param("userName", "crud_user")
                        .param("fullName", "Nguyễn CRUD Updated")
                        .param("email", "crud_user@example.com")
                        .param("phone", "0919998887")
                        .param("passWord", "")
                        .param("roleid", "5")
                        .param("status", "0")
                        .session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users/searchpaginated"));

        User afterBlankPassEdit = userService.findById(created.getId()).orElseThrow();
        assertThat(afterBlankPassEdit.getFullName()).isEqualTo("Nguyễn CRUD Updated");
        assertThat(afterBlankPassEdit.getPassWord()).isEqualTo(oldHash);
        assertThat(afterBlankPassEdit.getRoleid()).isEqualTo(Constant.ROLE_USER);
        assertThat(afterBlankPassEdit.getStatus()).isEqualTo(0);

        // Edit with new password updates hash
        mockMvc.perform(multipart("/admin/users/saveOrUpdate")
                        .param("id", String.valueOf(created.getId()))
                        .param("userName", "crud_user")
                        .param("fullName", "Nguyễn CRUD Updated")
                        .param("email", "crud_user@example.com")
                        .param("passWord", "newpass99")
                        .param("roleid", "5")
                        .param("status", "1")
                        .session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users/searchpaginated"));

        User afterNewPassEdit = userService.findById(created.getId()).orElseThrow();
        assertThat(PasswordUtil.verifyPassword("newpass99", afterNewPassEdit.getPassWord())).isTrue();

        // Admin cannot self-demote or self-delete
        User admin = userService.get("admin");
        mockMvc.perform(multipart("/admin/users/saveOrUpdate")
                        .param("id", String.valueOf(admin.getId()))
                        .param("userName", admin.getUserName())
                        .param("fullName", admin.getFullName())
                        .param("email", admin.getEmail())
                        .param("roleid", "5")
                        .param("status", "1")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user/addOrEdit"))
                .andExpect(model().attributeExists("alert"));

        mockMvc.perform(get("/admin/users/delete/" + admin.getId()).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users/searchpaginated"))
                .andExpect(flash().attributeExists("error"));
        assertThat(userService.get("admin")).isNotNull();

        // Delete created user
        mockMvc.perform(get("/admin/users/delete/" + created.getId()).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users/searchpaginated"))
                .andExpect(flash().attributeExists("message"));
        assertThat(userService.findById(created.getId())).isEmpty();
    }
}
