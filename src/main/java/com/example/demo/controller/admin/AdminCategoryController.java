package com.example.demo.controller.admin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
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

import com.example.demo.entity.Category;
import com.example.demo.service.ICategoryService;

@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private static final int MAX_VISIBLE_PAGES = 5;

    private final ICategoryService categoryService;
    private final Path uploadRoot;

    public AdminCategoryController(
            ICategoryService categoryService,
            @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.categoryService = categoryService;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @RequestMapping({ "", "/", "/searchpaginated" })
    public String search(
            ModelMap model,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam("page") Optional<Integer> page,
            @RequestParam("size") Optional<Integer> size) {

        int currentPage = Math.max(1, page.orElse(1));
        int pageSize = normalizePageSize(size.orElse(3));
        String keyword = (name != null) ? name.trim() : "";

        Pageable pageable = PageRequest.of(currentPage - 1, pageSize, Sort.by("name").ascending());
        Page<Category> resultPage = fetchCategoryPage(keyword, pageable);

        int totalPages = resultPage.getTotalPages();
        if (totalPages > 0 && currentPage > totalPages) {
            currentPage = totalPages;
            pageable = PageRequest.of(currentPage - 1, pageSize, Sort.by("name").ascending());
            resultPage = fetchCategoryPage(keyword, pageable);
            totalPages = resultPage.getTotalPages();
        }

        if (StringUtils.hasText(keyword)) {
            model.addAttribute("name", keyword);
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

        model.addAttribute("categoryPage", resultPage);
        return "admin/category/list";
    }

    @GetMapping("/add")
    public String addForm(ModelMap model) {
        Category category = new Category();
        category.setStatus(1);
        model.addAttribute("category", category);
        model.addAttribute("isEdit", false);
        return "admin/category/addOrEdit";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") Integer id, ModelMap model, RedirectAttributes redirectAttributes) {
        Optional<Category> opt = categoryService.findById(id);
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "Không tìm thấy danh mục có ID = " + id);
            return "redirect:/admin/categories/searchpaginated";
        }
        model.addAttribute("category", opt.get());
        model.addAttribute("isEdit", true);
        return "admin/category/addOrEdit";
    }

    @PostMapping("/saveOrUpdate")
    public String saveOrUpdate(
            @RequestParam(name = "id", required = false) Integer id,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "images", required = false) String images,
            @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam(name = "status", defaultValue = "1") int status,
            ModelMap model,
            RedirectAttributes redirectAttributes) {

        String trimmedName = (name == null) ? "" : name.trim();
        boolean isEdit = (id != null);

        Category entity;
        String oldImage = null;
        if (isEdit) {
            Optional<Category> existing = categoryService.findById(id);
            if (existing.isEmpty()) {
                redirectAttributes.addFlashAttribute("message", "Danh mục không tồn tại!");
                return "redirect:/admin/categories/searchpaginated";
            }
            entity = existing.get();
            oldImage = entity.getImages();
        } else {
            entity = new Category();
        }

        if (trimmedName.isEmpty() || trimmedName.length() > 100) {
            entity.setName(trimmedName);
            entity.setImages(images);
            entity.setStatus(status == 1 ? 1 : 0);
            model.addAttribute("category", entity);
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("alert", trimmedName.isEmpty()
                    ? "Tên danh mục không được để trống!"
                    : "Tên danh mục không được vượt quá 100 ký tự!");
            return "admin/category/addOrEdit";
        }

        entity.setName(trimmedName);
        entity.setStatus(status == 1 ? 1 : 0);

        try {
            entity.setImages(resolveImage(imageFile, images, oldImage));
        } catch (IOException e) {
            model.addAttribute("category", entity);
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("alert", "Lỗi khi lưu tệp hình ảnh: " + e.getMessage());
            return "admin/category/addOrEdit";
        }

        categoryService.save(entity);
        redirectAttributes.addFlashAttribute("message",
                isEdit ? "Cập nhật danh mục thành công!" : "Thêm mới danh mục thành công!");
        return "redirect:/admin/categories/searchpaginated";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        Optional<Category> opt = categoryService.findById(id);
        if (opt.isPresent()) {
            String oldImage = opt.get().getImages();
            categoryService.deleteById(id);
            deleteLocalImageQuietly(oldImage);
            redirectAttributes.addFlashAttribute("message", "Đã xóa danh mục thành công!");
        } else {
            redirectAttributes.addFlashAttribute("message", "Không tìm thấy danh mục để xóa!");
        }
        return "redirect:/admin/categories/searchpaginated";
    }

    private Page<Category> fetchCategoryPage(String keyword, Pageable pageable) {
        if (StringUtils.hasText(keyword)) {
            return categoryService.findByNameContaining(keyword, pageable);
        }
        return categoryService.findAll(pageable);
    }

    private int normalizePageSize(int requested) {
        return switch (requested) {
            case 3, 5, 10, 15, 20 -> requested;
            default -> 3;
        };
    }

    private String resolveImage(MultipartFile imageFile, String imageUrlParam, String oldImage) throws IOException {
        if (imageFile != null && !imageFile.isEmpty() && imageFile.getOriginalFilename() != null
                && !imageFile.getOriginalFilename().isBlank()) {
            Files.createDirectories(uploadRoot);
            deleteLocalImageQuietly(oldImage);

            String original = Paths.get(imageFile.getOriginalFilename()).getFileName().toString();
            int dot = original.lastIndexOf('.');
            String ext = (dot >= 0 && dot < original.length() - 1) ? original.substring(dot + 1) : "png";
            String fileName = System.currentTimeMillis() + "." + ext;
            Path target = uploadRoot.resolve(fileName).normalize();
            Files.copy(imageFile.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        }
        if (imageUrlParam != null && !imageUrlParam.trim().isEmpty()) {
            return imageUrlParam.trim();
        }
        return oldImage;
    }

    private void deleteLocalImageQuietly(String imageName) {
        if (imageName == null || imageName.isBlank()
                || imageName.startsWith("http://") || imageName.startsWith("https://")) {
            return;
        }
        try {
            Path path = uploadRoot.resolve(Paths.get(imageName).getFileName().toString()).normalize();
            if (path.startsWith(uploadRoot)) {
                Files.deleteIfExists(path);
            }
        } catch (IOException ignored) {
        }
    }
}
