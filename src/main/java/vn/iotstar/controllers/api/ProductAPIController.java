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
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.Response;
import vn.iotstar.services.CategoryService;
import vn.iotstar.services.ProductService;
import vn.iotstar.services.StorageService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
@Tag(name = "Product API", description = "CRUD RESTful API quản lý Product trên Spring Boot 3")
public class ProductAPIController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final StorageService storageService;

    @Operation(summary = "Lấy tất cả sản phẩm (Product)")
    @GetMapping
    public ResponseEntity<Response> getAllProducts() {
        return ResponseEntity.ok(new Response(true, "Thành công", productService.findAll()));
    }

    @Operation(summary = "Tìm kiếm, lọc theo Category và phân trang sản phẩm (Product)")
    @GetMapping("/page")
    public ResponseEntity<Response> getProductsPage(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Page<ProductDTO> productPage = productService.findAll(
                keyword,
                categoryId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"))
        );
        return ResponseEntity.ok(new Response(true, "Thành công", productPage));
    }

    @Operation(summary = "Lấy chi tiết sản phẩm theo ID")
    @GetMapping("/{id}")
    public ResponseEntity<Response> getProductById(@PathVariable Long id) {
        Optional<ProductDTO> product = productService.findById(id);
        return product.map(value -> ResponseEntity.ok(new Response(true, "Thành công", value)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new Response(false, "Không tìm thấy Product với id = " + id, null)));
    }

    @Operation(summary = "Thêm mới sản phẩm (Multipart Form - hỗ trợ upload ảnh)")
    @PostMapping(value = "/addProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> addProduct(
            @RequestParam("name") String name,
            @RequestParam("price") BigDecimal price,
            @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "imageUrl", required = false) String imageUrl,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {

        if (!StringUtils.hasText(name)) {
            return ResponseEntity.badRequest().body(new Response(false, "Tên sản phẩm không được để trống", null));
        }

        Category category = null;
        if (categoryId != null && categoryId > 0) {
            category = categoryService.findById(categoryId).orElse(null);
            if (category == null) {
                return ResponseEntity.badRequest().body(new Response(false, "Category không tồn tại", null));
            }
        }

        String savedImage = imageUrl;
        if (imageFile != null && !imageFile.isEmpty()) {
            savedImage = storageService.store(imageFile, "products");
        }

        Product product = Product.builder()
                .name(name.trim())
                .price(price)
                .quantity(quantity)
                .description(description)
                .images(savedImage)
                .createdAt(LocalDateTime.now())
                .category(category)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new Response(true, "Thêm Product thành công", productService.save(product)));
    }

    @Operation(summary = "Thêm mới sản phẩm (JSON)")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> createProductJson(@Valid @RequestBody ProductDTO dto) {
        Category category = null;
        if (dto.getCategoryId() != null && dto.getCategoryId() > 0) {
            category = categoryService.findById(dto.getCategoryId()).orElse(null);
            if (category == null) {
                return ResponseEntity.badRequest().body(new Response(false, "Category không tồn tại", null));
            }
        }

        Product product = Product.builder()
                .name(dto.getName().trim())
                .price(dto.getPrice())
                .quantity(dto.getQuantity())
                .description(dto.getDescription())
                .images(dto.getImages())
                .createdAt(LocalDateTime.now())
                .category(category)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new Response(true, "Thêm Product thành công", productService.save(product)));
    }

    @Operation(summary = "Cập nhật sản phẩm (Multipart Form - hỗ trợ upload ảnh)")
    @PutMapping(value = "/updateProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> updateProduct(
            @RequestParam("id") Long id,
            @RequestParam("name") String name,
            @RequestParam("price") BigDecimal price,
            @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "imageUrl", required = false) String imageUrl,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {

        Optional<Product> optProduct = productService.findEntityById(id);
        if (optProduct.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Không tìm thấy Product với id = " + id, null));
        }

        Product product = optProduct.get();
        product.setName(name.trim());
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setDescription(description);

        if (categoryId != null && categoryId > 0) {
            Category category = categoryService.findById(categoryId).orElse(null);
            if (category == null) {
                return ResponseEntity.badRequest().body(new Response(false, "Category không tồn tại", null));
            }
            product.setCategory(category);
        }

        if (imageFile != null && !imageFile.isEmpty()) {
            product.setImages(storageService.store(imageFile, "products"));
        } else if (StringUtils.hasText(imageUrl)) {
            product.setImages(imageUrl.trim());
        }

        return ResponseEntity.ok(new Response(true, "Cập nhật Product thành công", productService.save(product)));
    }

    @Operation(summary = "Cập nhật sản phẩm theo ID (JSON)")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> updateProductJson(@PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
        Optional<Product> optProduct = productService.findEntityById(id);
        if (optProduct.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Không tìm thấy Product với id = " + id, null));
        }

        Product product = optProduct.get();
        product.setName(dto.getName().trim());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());
        product.setDescription(dto.getDescription());
        if (dto.getImages() != null) {
            product.setImages(dto.getImages());
        }
        if (dto.getCategoryId() != null && dto.getCategoryId() > 0) {
            Category category = categoryService.findById(dto.getCategoryId()).orElse(null);
            if (category == null) {
                return ResponseEntity.badRequest().body(new Response(false, "Category không tồn tại", null));
            }
            product.setCategory(category);
        }

        return ResponseEntity.ok(new Response(true, "Cập nhật Product thành công", productService.save(product)));
    }

    @Operation(summary = "Xóa sản phẩm theo RequestParam id")
    @DeleteMapping("/deleteProduct")
    public ResponseEntity<Response> deleteProductParam(@RequestParam("id") Long id) {
        return deleteProductInternal(id);
    }

    @Operation(summary = "Xóa sản phẩm theo PathVariable ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Response> deleteProductPath(@PathVariable Long id) {
        return deleteProductInternal(id);
    }

    private ResponseEntity<Response> deleteProductInternal(Long id) {
        Optional<ProductDTO> optProduct = productService.findById(id);
        if (optProduct.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Không tìm thấy Product với id = " + id, null));
        }
        productService.deleteById(id);
        return ResponseEntity.ok(new Response(true, "Xóa Product thành công", optProduct.get()));
    }
}
