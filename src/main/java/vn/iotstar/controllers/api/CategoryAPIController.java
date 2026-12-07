package vn.iotstar.controllers.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.dto.CategoryDTO;
import vn.iotstar.entity.Category;
import vn.iotstar.model.Response;
import vn.iotstar.services.CategoryService;
import vn.iotstar.services.StorageService;

import java.util.Optional;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
@Tag(name = "Category API", description = "CRUD RESTful API quản lý Category trên Spring Boot 3")
public class CategoryAPIController {

    private final CategoryService categoryService;
    private final StorageService storageService;

    @Operation(summary = "Lấy tất cả danh mục (Category)")
    @GetMapping
    public ResponseEntity<Response> getAllCategory() {
        return ResponseEntity.ok(new Response(true, "Thành công", categoryService.findAll()));
    }

    @Operation(summary = "Tìm kiếm và phân trang danh mục (Category)")
    @GetMapping("/page")
    public ResponseEntity<Response> getCategoriesPage(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Page<Category> categoryPage = categoryService.findAll(
                keyword,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "categoryId"))
        );
        return ResponseEntity.ok(new Response(true, "Thành công", categoryPage));
    }

    @Operation(summary = "Lấy chi tiết Category theo ID (GET)")
    @GetMapping("/{id}")
    public ResponseEntity<Response> getCategoryById(@PathVariable Integer id) {
        Optional<Category> category = categoryService.findById(id);
        return category.map(value -> ResponseEntity.ok(new Response(true, "Thành công", value)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new Response(false, "Không tìm thấy Category với id = " + id, null)));
    }

    @Operation(summary = "Lấy chi tiết Category theo ID (POST)")
    @PostMapping("/getCategory")
    public ResponseEntity<Response> getCategory(@RequestParam("id") Integer id) {
        Optional<Category> category = categoryService.findById(id);
        return category.map(value -> ResponseEntity.ok(new Response(true, "Thành công", value)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new Response(false, "Thất bại: Không tìm thấy Category", null)));
    }

    @Operation(summary = "Thêm mới Category (Multipart Form - hỗ trợ upload ảnh)")
    @PostMapping(value = "/addCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> addCategory(
            @RequestParam("categoryname") String categoryname,
            @RequestParam(value = "status", defaultValue = "1") Integer status,
            @RequestParam(value = "imageUrl", required = false) String imageUrl,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {

        if (!StringUtils.hasText(categoryname)) {
            return ResponseEntity.badRequest().body(new Response(false, "Tên danh mục không được để trống", null));
        }
        if (categoryService.findByCategoryname(categoryname.trim()).isPresent()) {
            return ResponseEntity.badRequest().body(new Response(false, "Category đã tồn tại trong hệ thống", null));
        }

        String savedImage = imageUrl;
        if (icon != null && !icon.isEmpty()) {
            savedImage = storageService.store(icon, "categories");
        }

        Category category = Category.builder()
                .categoryname(categoryname.trim())
                .images(savedImage)
                .status(status != null ? status : 1)
                .build();

        Category saved = categoryService.save(category);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new Response(true, "Thêm Category thành công", saved));
    }

    @Operation(summary = "Thêm mới Category (JSON)")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> createCategoryJson(@Valid @RequestBody CategoryDTO dto) {
        if (categoryService.findByCategoryname(dto.getCategoryname().trim()).isPresent()) {
            return ResponseEntity.badRequest().body(new Response(false, "Category đã tồn tại trong hệ thống", null));
        }
        Category category = Category.builder()
                .categoryname(dto.getCategoryname().trim())
                .images(dto.getImages())
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new Response(true, "Thêm Category thành công", categoryService.save(category)));
    }

    @Operation(summary = "Cập nhật Category (Multipart Form - hỗ trợ upload ảnh)")
    @PutMapping(value = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> updateCategory(
            @RequestParam("categoryId") Integer categoryId,
            @RequestParam("categoryname") String categoryname,
            @RequestParam(value = "status", defaultValue = "1") Integer status,
            @RequestParam(value = "imageUrl", required = false) String imageUrl,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {

        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Không tìm thấy Category với id = " + categoryId, null));
        }

        Category category = optCategory.get();
        category.setCategoryname(categoryname.trim());
        category.setStatus(status != null ? status : 1);

        if (icon != null && !icon.isEmpty()) {
            category.setImages(storageService.store(icon, "categories"));
        } else if (StringUtils.hasText(imageUrl)) {
            category.setImages(imageUrl.trim());
        }

        return ResponseEntity.ok(new Response(true, "Cập nhật Category thành công", categoryService.save(category)));
    }

    @Operation(summary = "Cập nhật Category theo ID (JSON)")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> updateCategoryJson(@PathVariable Integer id, @Valid @RequestBody CategoryDTO dto) {
        Optional<Category> optCategory = categoryService.findById(id);
        if (optCategory.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Không tìm thấy Category với id = " + id, null));
        }

        Category category = optCategory.get();
        category.setCategoryname(dto.getCategoryname().trim());
        if (dto.getImages() != null) {
            category.setImages(dto.getImages());
        }
        if (dto.getStatus() != null) {
            category.setStatus(dto.getStatus());
        }
        return ResponseEntity.ok(new Response(true, "Cập nhật Category thành công", categoryService.save(category)));
    }

    @Operation(summary = "Xóa Category theo RequestParam categoryId")
    @DeleteMapping("/deleteCategory")
    public ResponseEntity<Response> deleteCategoryParam(@RequestParam("categoryId") Integer categoryId) {
        return deleteCategoryInternal(categoryId);
    }

    @Operation(summary = "Xóa Category theo PathVariable ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Response> deleteCategoryPath(@PathVariable Integer id) {
        return deleteCategoryInternal(id);
    }

    private ResponseEntity<Response> deleteCategoryInternal(Integer id) {
        Optional<Category> optCategory = categoryService.findById(id);
        if (optCategory.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Không tìm thấy Category với id = " + id, null));
        }
        categoryService.deleteById(id);
        return ResponseEntity.ok(new Response(true, "Xóa Category thành công", optCategory.get()));
    }
}
