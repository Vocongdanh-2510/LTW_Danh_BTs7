# Bài tập 08 (Mục 5) - Spring Boot 3 GraphQL API, AJAX & Thymeleaf

- **Sinh viên thực hiện:** Võ Công Danh
- **MSSV:** `24110010`
- **Môn học:** Lập trình Web (Chiều Thứ 7)
- **Nội dung:** Xây dựng API với **GraphQL** và render dữ liệu bằng **jQuery AJAX** trên giao diện **Thymeleaf** cho 2 bảng `Category` và `Product`.

---

## 1. Công nghệ sử dụng
- **Backend:** Java 17, Spring Boot 3.2.5 (`spring-boot-starter-web`, `spring-boot-starter-graphql`, `spring-boot-starter-data-jpa`, `spring-boot-starter-thymeleaf`, `spring-boot-starter-validation`)
- **Database:** Microsoft SQL Server (`webst2`)
- **Frontend:** Thymeleaf + Thymeleaf Layout Dialect, Bootstrap 5.3, Bootstrap Icons, jQuery 3.7 (AJAX `POST /graphql`), Google Font `Be Vietnam Pro`
- **Công cụ:** Maven Wrapper (`mvnw`), Lombok, GraphiQL Playground

---

## 2. Chức năng đã thực hiện (Theo yêu cầu Mục 5)
1. **Trang Home (`/`) — GraphQL + AJAX trên Thymeleaf:**
   - Hiển thị tất cả `Product` có **giá (`price`) từ thấp đến cao** (`productsOrderByPriceAsc`).
   - Chọn **01 `Category`** (qua dropdown hoặc nút pill) để lấy và hiển thị tất cả `Product` thuộc danh mục đó (`productsByCategory`).
2. **Quản lý `Category` (`/categories`) — CRUD, tìm kiếm & phân trang:**
   - Tìm kiếm theo tên danh mục (`keyword`), chọn kích thước trang (`5 / 10 / 20`), phân trang (`categoriesPage`).
   - Thêm mới, xem/cập nhật, xóa `Category` qua GraphQL Mutation (`createCategory`, `updateCategory`, `deleteCategory`).
   - Hỗ trợ upload file ảnh (`/api/upload`) hoặc nhập URL ảnh.
3. **Quản lý `Product` (`/products`) — CRUD, tìm kiếm & phân trang:**
   - Tìm kiếm theo tên sản phẩm (`keyword`), lọc theo `Category` (`categoryId`), chọn kích thước trang (`5 / 10 / 20`), phân trang (`productsPage`).
   - Thêm mới, xem/cập nhật, xóa `Product` qua GraphQL Mutation (`createProduct`, `updateProduct`, `deleteProduct`).
   - Hỗ trợ upload file ảnh (`/api/upload`) hoặc nhập URL ảnh.
4. **Tiện ích bổ sung:**
   - Tự động khởi tạo dữ liệu mẫu khi database trống (`DataInitializer`).
   - Tự động mở trình duyệt mặc định tại `http://localhost:8092/` ngay khi ứng dụng khởi động xong (`GraphqlAjaxApplication`).

---

## 3. GraphQL Schema & Operations
File schema: `src/main/resources/graphql/schema.graphqls`

### Queries
- `productsOrderByPriceAsc: [Product!]!` — Lấy tất cả sản phẩm sắp xếp giá tăng dần.
- `productsByCategory(categoryId: ID!): [Product!]!` — Lấy tất cả sản phẩm theo `categoryId`.
- `allCategories: [Category!]!`, `categoryById(id: ID!): Category`, `categoriesPage(keyword: String, page: Int = 0, size: Int = 5): CategoryPage!`
- `allProducts: [Product!]!`, `productById(id: ID!): Product`, `productsPage(keyword: String, categoryId: ID, page: Int = 0, size: Int = 5): ProductPage!`

### Mutations
- `createCategory(input: CategoryInput!): Category!`
- `updateCategory(id: ID!, input: CategoryInput!): Category!`
- `deleteCategory(id: ID!): Boolean!`
- `createProduct(input: ProductInput!): Product!`
- `updateProduct(id: ID!, input: ProductInput!): Product!`
- `deleteProduct(id: ID!): Boolean!`

### Ví dụ Query trong GraphiQL
```graphql
query {
  productsOrderByPriceAsc {
    id
    name
    price
    quantity
    category {
      categoryId
      categoryname
    }
  }
}
```

---

## 4. Cấu trúc thư mục chính
```text
src/main/java/vn/iotstar/
├── GraphqlAjaxApplication.java          # Main class + tự động mở trình duyệt khi chạy
├── configs/                             # DataInitializer, WebConfig (static /uploads)
├── controllers/
│   ├── HomeController.java              # Điều hướng /, /categories, /products
│   ├── UploadController.java            # REST endpoint upload ảnh (/api/upload)
│   └── graphql/
│       ├── CategoryGraphqlController.java
│       └── ProductGraphqlController.java
├── dto/                                 # CategoryInput, ProductInput, CategoryPageDTO, ProductPageDTO
├── entity/                              # Category, Product
├── repository/                          # CategoryRepository, ProductRepository
└── services/                            # CategoryService, ProductService, StorageService & impl

src/main/resources/
├── application.properties               # Cấu hình port 8092, SQL Server, GraphQL/GraphiQL
├── graphql/schema.graphqls              # GraphQL Schema
└── templates/
    ├── layouts/layout.html              # Layout chung + hàm AJAX callGraphQL()
    ├── fragments/                       # header.html, footer.html
    ├── index.html                       # Trang Home
    ├── categories.html                  # Trang CRUD + tìm kiếm + phân trang Category
    └── products.html                    # Trang CRUD + tìm kiếm + phân trang Product
```

---

## 5. Cấu hình & Hướng dẫn chạy

### Cấu hình Database (`src/main/resources/application.properties`)
- Đảm bảo SQL Server đang chạy ở `localhost:1433` với database `webst2`:
```properties
server.port=8092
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
Hoặc chạy trực tiếp class `vn.iotstar.GraphqlAjaxApplication` trong IDE. Ứng dụng sẽ tự mở trình duyệt tới trang Home.

### Kiểm thử
```bash
.\mvnw.cmd test
```

### Các đường dẫn truy cập
- **Trang Home:** http://localhost:8092/
- **Quản lý Category (GraphQL + AJAX):** http://localhost:8092/categories
- **Quản lý Product (GraphQL + AJAX):** http://localhost:8092/products
- **GraphQL Endpoint:** `POST http://localhost:8092/graphql`
- **GraphiQL Playground:** http://localhost:8092/graphiql

---

## 6. Liên kết các Repository (Theo yêu cầu Mục 6)
- **Mục 2, 3, 4 (RESTful API, Swagger 3 & AJAX):** https://github.com/Vocongdanh-2510/LTW_Danh_BTs7 (nhánh `main`)
- **Mục 5 (GraphQL API & AJAX trên Thymeleaf):** https://github.com/Vocongdanh-2510/LTW_Danh_BTs7-no2 (nhánh `main`) — hoặc nhánh `muc5-graphql` tại https://github.com/Vocongdanh-2510/LTW_Danh_BTs7/tree/muc5-graphql
