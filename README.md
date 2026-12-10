# Spring Boot 3 - GraphQL API, AJAX & Thymeleaf

- **Sinh viên:** Võ Công Danh (MSSV: 24110010)
- **Nội dung thực hiện (Mục 5):**
  - GraphQL API với Spring Boot (`spring-boot-starter-graphql`) + GraphiQL (`/graphiql`)
  - Render lên AJAX hiển thị trên Thymeleaf:
    - Hiển thị tất cả product có `price` từ thấp đến cao trên trang Home (`/`)
    - Lấy tất cả product của 01 category hiển thị trên trang Home (`/`)
    - CRUD, tìm kiếm có phân trang trên bảng `Product` (`/products`) và `Category` (`/categories`)

## Cách chạy
```bash
./mvnw spring-boot:run
```
- Trang Home: `http://localhost:8092/`
- Quản lý Category (GraphQL + AJAX): `http://localhost:8092/categories`
- Quản lý Product (GraphQL + AJAX): `http://localhost:8092/products`
- GraphiQL Playground: `http://localhost:8092/graphiql`
