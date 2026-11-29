package com.example.demo.controller.admin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.util.Constant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private static final int MAX_VISIBLE_PAGES = 5;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UserService userService;
    private final Path uploadRoot;

    public AdminUserController(
            UserService userService,
            @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.userService = userService;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @RequestMapping({ "", "/", "/searchpaginated" })
    public String search(
            ModelMap model,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam("page") Optional<Integer> page,
            @RequestParam("size") Optional<Integer> size) {

        int currentPage = Math.max(1, page.orElse(1));
        int pageSize = normalizePageSize(size.orElse(5));
        String trimmedKeyword = (keyword != null) ? keyword.trim() : "";

        Pageable pageable = PageRequest.of(currentPage - 1, pageSize, Sort.by("id").ascending());
        Page<User> resultPage = fetchUserPage(trimmedKeyword, pageable);

        int totalPages = resultPage.getTotalPages();
        if (totalPages > 0 && currentPage > totalPages) {
            currentPage = totalPages;
            pageable = PageRequest.of(currentPage - 1, pageSize, Sort.by("id").ascending());
            resultPage = fetchUserPage(trimmedKeyword, pageable);
            totalPages = resultPage.getTotalPages();
        }

        if (StringUtils.hasText(trimmedKeyword)) {
            model.addAttribute("keyword", trimmedKeyword);
        }

        if (totalPages > 0) {
            int start = Math.max(1, currentPage - 2);
            int end = Math.min(currentPage + 2, totalPages);
            if (totalPages > MAX_VISIBLE_PAGES) {
                if (end == totalPages) {
                    start = Math.max(1, end - MAX_VISIBLE_PAGES + 1);
                } else if (start == 1) {
                    end = Math.min(totalPages, start + MAX_VISIBLE_PAGES - 1);
                }
            }
            List<Integer> pageNumbers = IntStream.rangeClosed(start, end)
                    .boxed()
                    .collect(Collectors.toList());
            model.addAttribute("pageNumbers", pageNumbers);
        }

        model.addAttribute("userPage", resultPage);
        return "admin/user/list";
    }

    @GetMapping("/add")
    public String addForm(ModelMap model) {
        User user = new User();
        user.setRoleid(Constant.ROLE_USER);
        user.setStatus(1);
        model.addAttribute("user", user);
        model.addAttribute("isEdit", false);
        return "admin/user/addOrEdit";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") Integer id, ModelMap model, RedirectAttributes redirectAttributes) {
        Optional<User> opt = userService.findById(id);
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy người dùng có ID = " + id);
            return "redirect:/admin/users/searchpaginated";
        }
        model.addAttribute("user", opt.get());
        model.addAttribute("isEdit", true);
        return "admin/user/addOrEdit";
    }

    @PostMapping("/saveOrUpdate")
    public String saveOrUpdate(
            @RequestParam(name = "id", required = false) Integer id,
            @RequestParam(name = "userName", required = false) String userName,
            @RequestParam(name = "fullName", required = false) String fullName,
            @RequestParam(name = "email", required = false) String email,
            @RequestParam(name = "phone", required = false) String phone,
            @RequestParam(name = "passWord", required = false) String passWord,
            @RequestParam(name = "roleid", defaultValue = "5") int roleid,
            @RequestParam(name = "status", defaultValue = "1") int status,
            @RequestParam(name = "avatar", required = false) String avatar,
            @RequestParam(name = "avatarFile", required = false) MultipartFile avatarFile,
            HttpServletRequest request,
            ModelMap model,
            RedirectAttributes redirectAttributes) {

        boolean isEdit = (id != null);
        String trimmedUserName = trim(userName);
        String trimmedFullName = trim(fullName);
        String trimmedEmail = trim(email);
        String trimmedPhone = trim(phone);
        int normalizedRole = normalizeRole(roleid);
        int normalizedStatus = (status == 1) ? 1 : 0;

        User entity;
        String oldAvatar = null;
        String oldPasswordHash = null;
        if (isEdit) {
            Optional<User> existing = userService.findById(id);
            if (existing.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Người dùng không tồn tại!");
                return "redirect:/admin/users/searchpaginated";
            }
            entity = existing.get();
            oldAvatar = entity.getAvatar();
            oldPasswordHash = entity.getPassWord();
        } else {
            entity = new User();
        }

        User currentAdmin = getSessionAccount(request);
        String validationError = validateUserInput(
                id, isEdit, trimmedUserName, trimmedFullName, trimmedEmail, trimmedPhone,
                passWord, normalizedRole, normalizedStatus, currentAdmin);

        if (validationError != null) {
            entity.setUserName(trimmedUserName);
            entity.setFullName(trimmedFullName);
            entity.setEmail(trimmedEmail);
            entity.setPhone(trimmedPhone);
            entity.setRoleid(normalizedRole);
            entity.setStatus(normalizedStatus);
            entity.setAvatar(StringUtils.hasText(avatar) ? avatar.trim() : oldAvatar);
            if (isEdit) {
                entity.setPassWord(oldPasswordHash);
            }
            model.addAttribute("user", entity);
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("alert", validationError);
            return "admin/user/addOrEdit";
        }

        entity.setUserName(trimmedUserName);
        entity.setFullName(trimmedFullName);
        entity.setEmail(trimmedEmail);
        entity.setPhone(trimmedPhone.isEmpty() ? null : trimmedPhone);
        entity.setRoleid(normalizedRole);
        entity.setStatus(normalizedStatus);

        if (!isEdit || (passWord != null && !passWord.isEmpty())) {
            entity.setPassWord(passWord);
        } else {
            entity.setPassWord(oldPasswordHash);
        }

        try {
            entity.setAvatar(resolveAvatar(avatarFile, avatar, oldAvatar));
        } catch (IOException e) {
            if (isEdit) {
                entity.setPassWord(oldPasswordHash);
            }
            model.addAttribute("user", entity);
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("alert", "Lỗi khi lưu tệp ảnh đại diện: " + e.getMessage());
            return "admin/user/addOrEdit";
        }

        User saved = userService.save(entity);
        if (currentAdmin != null && currentAdmin.getId() != null && currentAdmin.getId().equals(saved.getId())) {
            request.getSession(true).setAttribute(Constant.SESSION_ACCOUNT, saved);
        }

        redirectAttributes.addFlashAttribute("message",
                isEdit ? "Cập nhật người dùng thành công!" : "Thêm mới người dùng thành công!");
        return "redirect:/admin/users/searchpaginated";
    }

    @GetMapping("/delete/{id}")
    public String delete(
            @PathVariable("id") Integer id,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        User currentAdmin = getSessionAccount(request);
        if (currentAdmin != null && currentAdmin.getId() != null && currentAdmin.getId().equals(id)) {
            redirectAttributes.addFlashAttribute("error", "Không thể xóa tài khoản đang đăng nhập!");
            return "redirect:/admin/users/searchpaginated";
        }

        Optional<User> opt = userService.findById(id);
        if (opt.isPresent()) {
            String oldAvatar = opt.get().getAvatar();
            userService.deleteById(id);
            deleteLocalAvatarQuietly(oldAvatar);
            redirectAttributes.addFlashAttribute("message", "Đã xóa người dùng thành công!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy người dùng để xóa!");
        }
        return "redirect:/admin/users/searchpaginated";
    }

    private String validateUserInput(
            Integer id,
            boolean isEdit,
            String userName,
            String fullName,
            String email,
            String phone,
            String passWord,
            int roleid,
            int status,
            User currentAdmin) {

        if (userName.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
            return "Vui lòng nhập đầy đủ tài khoản, họ tên và email!";
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return "Định dạng email không hợp lệ!";
        }
        if (!phone.isEmpty() && !phone.matches("^[0-9]{9,11}$")) {
            return "Số điện thoại phải gồm 9-11 chữ số!";
        }
        if (!isEdit) {
            if (passWord == null || passWord.length() < 6) {
                return "Mật khẩu phải có ít nhất 6 ký tự!";
            }
        } else if (passWord != null && !passWord.isEmpty() && passWord.length() < 6) {
            return "Mật khẩu mới phải có ít nhất 6 ký tự!";
        }

        if (isEdit) {
            if (userService.checkExistUsernameExceptUser(userName, id)) {
                return "Tài khoản đã tồn tại!";
            }
            if (userService.checkExistEmailExceptUser(email, id)) {
                return "Email đã tồn tại!";
            }
            if (!phone.isEmpty() && userService.checkExistPhoneExceptUser(phone, id)) {
                return "Số điện thoại đã tồn tại!";
            }
            if (currentAdmin != null && currentAdmin.getId() != null && currentAdmin.getId().equals(id)) {
                if (roleid != Constant.ROLE_ADMIN || status != 1) {
                    return "Không thể tự hạ quyền hoặc khóa tài khoản đang đăng nhập!";
                }
            }
        } else {
            if (userService.checkExistUsername(userName)) {
                return "Tài khoản đã tồn tại!";
            }
            if (userService.checkExistEmail(email)) {
                return "Email đã tồn tại!";
            }
            if (!phone.isEmpty() && userService.checkExistPhone(phone)) {
                return "Số điện thoại đã tồn tại!";
            }
        }
        return null;
    }

    private Page<User> fetchUserPage(String keyword, Pageable pageable) {
        if (StringUtils.hasText(keyword)) {
            return userService.search(keyword, pageable);
        }
        return userService.findAll(pageable);
    }

    private int normalizePageSize(int requested) {
        return switch (requested) {
            case 3, 5, 10, 15, 20 -> requested;
            default -> 5;
        };
    }

    private int normalizeRole(int roleid) {
        return switch (roleid) {
            case Constant.ROLE_ADMIN, Constant.ROLE_MANAGER, Constant.ROLE_USER -> roleid;
            default -> Constant.ROLE_USER;
        };
    }

    private User getSessionAccount(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (User) session.getAttribute(Constant.SESSION_ACCOUNT) : null;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String resolveAvatar(MultipartFile avatarFile, String avatarUrlParam, String oldAvatar) throws IOException {
        if (avatarFile != null && !avatarFile.isEmpty() && avatarFile.getOriginalFilename() != null
                && !avatarFile.getOriginalFilename().isBlank()) {
            Files.createDirectories(uploadRoot);
            deleteLocalAvatarQuietly(oldAvatar);

            String original = Paths.get(avatarFile.getOriginalFilename()).getFileName().toString();
            int dot = original.lastIndexOf('.');
            String ext = (dot >= 0 && dot < original.length() - 1) ? original.substring(dot + 1) : "png";
            String fileName = System.currentTimeMillis() + "." + ext;
            Path target = uploadRoot.resolve(fileName).normalize();
            Files.copy(avatarFile.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        }
        if (avatarUrlParam != null && !avatarUrlParam.trim().isEmpty()) {
            return avatarUrlParam.trim();
        }
        return oldAvatar;
    }

    private void deleteLocalAvatarQuietly(String avatarName) {
        if (avatarName == null || avatarName.isBlank()
                || "avata.png".equals(avatarName) || "avatar.png".equals(avatarName)
                || avatarName.startsWith("http://") || avatarName.startsWith("https://")) {
            return;
        }
        try {
            Path path = uploadRoot.resolve(Paths.get(avatarName).getFileName().toString()).normalize();
            if (path.startsWith(uploadRoot)) {
                Files.deleteIfExists(path);
            }
        } catch (IOException ignored) {
        }
    }
}
