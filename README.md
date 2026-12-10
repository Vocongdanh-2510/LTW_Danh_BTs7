# Bài tập 08 (Mục 2, 3, 4) - Spring Boot 3 CRUD RESTful API, Swagger 3 & AJAX

- **Sinh viên thực hiện:** Võ Công Danh
- **MSSV:** `24110010`
- **Môn học:** Lập trình Web (Chiều Thứ 7)
- **Nội dung:** Xây dựng RESTful API với Spring Boot 3, tích hợp tài liệu API Swagger 3 (OpenAPI 3) và render giao diện CRUD bằng jQuery AJAX trên Thymeleaf cho `Category` và `Product`.

---

## 1. Công nghệ sử dụng
- **Backend:** Java 17, Spring Boot 3 (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-thymeleaf`, `springdoc-openapi-starter-webmvc-ui`)
- **Database:** Microsoft SQL Server (`webst2`)
- **Frontend:** Thymeleaf + Layout Dialect, Bootstrap 5, jQuery AJAX
- **Tài liệu API:** Swagger 3 / OpenAPI 3 (`/swagger-ui.html`, `/v3/api-docs`)

---

## 2. Chức năng đã thực hiện (Theo yêu cầu Mục 2, 3, 4)
1. **Mục 2 — CRUD RESTful API Category trên Spring Boot 3:**
   - Cung cấp các API chuẩn REST cho bảng `Category` (`/api/category`) với dữ liệu trả về qua DTO `Response`.
2. **Mục 3 — Cấu hình Swagger 3 (OpenAPI 3):**
   - Cấu hình `OpenApiConfig` và các endpoint Swagger UI (`/swagger-ui.html`) và OpenAPI JSON (`/v3/api-docs`).
3. **Mục 4 — RESTful API & render lên AJAX cho CRUD `Product` và `Category`:**
   - Giao diện Thymeleaf kết hợp jQuery AJAX (`/categories`, `/products`) thực hiện thêm, sửa, xóa, tìm kiếm, phân trang và upload ảnh cho cả `Category` (`/api/category`) và `Product` (`/api/product`).

---

## 3. Cấu trúc thư mục chính
```text
src/main/java/vn/iotstar/
├── RestApiSwaggerAjaxApplication.java
├── configs/                             # DataInitializer, OpenApiConfig, WebConfig
├── controllers/
│   ├── HomeController.java              # Điều hướng /, /categories, /products
│   └── api/
│       ├── CategoryAPIController.java   # RESTful API Category
│       └── ProductAPIController.java    # RESTful API Product
├── dto/                                 # CategoryDTO, ProductDTO
├── entity/                              # Category, Product
├── model/Response.java                  # Wrapper response chuẩn
├── repository/                          # CategoryRepository, ProductRepository
└── services/                            # CategoryService, ProductService, StorageService & impl

src/main/resources/
├── application.properties               # Port 8091, SQL Server, Swagger 3
└── templates/
    ├── index.html
    ├── categories/ajax.html
    ├── products/ajax.html
    ├── layouts/layout.html
    └── fragments/                       # header.html, footer.html
```

---

## 4. Cấu hình & Hướng dẫn chạy

### Cấu hình Database (`src/main/resources/application.properties`)
```properties
server.port=8091
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=webst2;encrypt=false;trustServerCertificate=true;sslProtocol=TLSv1.2;characterEncoding=UTF-8
spring.datasource.username=sa
spring.datasource.password=1234567@a$
```

### Chạy ứng dụng
```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows (PowerShell / CMD)
.\mvnw.cmd spring-boot:run
```

### Các đường dẫn truy cập
- **Trang chủ:** http://localhost:8091/
- **Quản lý Category (AJAX):** http://localhost:8091/categories
- **Quản lý Product (AJAX):** http://localhost:8091/products
- **Swagger 3 UI:** http://localhost:8091/swagger-ui.html
- **OpenAPI Docs:** http://localhost:8091/v3/api-docs

---

## 5. Liên kết các Repository (Theo yêu cầu Mục 6)
- **Mục 2, 3, 4 (RESTful API, Swagger 3 & AJAX):** https://github.com/Vocongdanh-2510/LTW_Danh_BTs7 (nhánh `main`)
- **Mục 5 (GraphQL API & AJAX trên Thymeleaf):** https://github.com/Vocongdanh-2510/LTW_Danh_BTs7-no2 (nhánh `main`) — hoặc nhánh `muc5-graphql` tại https://github.com/Vocongdanh-2510/LTW_Danh_BTs7/tree/muc5-graphql
