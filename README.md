# Spring Boot 4 — RESTful API + AJAX CRUD (Mục 4) & GraphQL + Thymeleaf AJAX (Mục 5)

Project thực hiện đầy đủ **Mục 4** và **Mục 5**:
- **Mục 4:** RESTful API (`/api/category`, `/api/product`) kèm upload ảnh & render CRUD bằng **jQuery AJAX + Bootstrap 5 Modal** trên Thymeleaf.
- **Mục 5:** API **GraphQL** (`/graphql` + **GraphiQL** `/graphiql`) và render bằng **AJAX trên Thymeleaf** gồm:
  - Trang Home hiển thị tất cả sản phẩm có `unitPrice` từ thấp đến cao (`productsByPriceAsc`).
  - Lọc và lấy tất cả sản phẩm thuộc 01 Category ngay trên trang Home (`productsByCategory`).
  - CRUD, tìm kiếm và phân trang cho cả bảng `Category` (`categoriesPage`) và bảng `Product` (`productsPage`).

---

## 1. Công nghệ & Phiên bản
- **Java 21** (tương thích JDK 21+)
- **Spring Boot 4.2.0** (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-graphql`, `spring-boot-starter-thymeleaf`, `thymeleaf-layout-dialect`)
- **Swagger 3 / OpenAPI 3:** `springdoc-openapi-starter-webmvc-ui:3.2.1`
- **Database:** SQL Server (`webst_graphql`) & H2 (chạy test tự động)
- **Frontend:** Thymeleaf + Bootstrap 5.3 + Font Awesome 6 + jQuery 3.7 AJAX

---

## 2. Cấu hình & Chạy ứng dụng

1. Tạo database `webst_graphql` trên SQL Server (hoặc chỉnh thông tin kết nối trong `src/main/resources/application.properties`):
   ```sql
   CREATE DATABASE webst_graphql;
   ```
2. Import vào **Spring Tools for Eclipse** (**File → Import → Maven → Existing Maven Projects** → chọn `springboot-ajax-graphql`) và chạy `SpringbootAjaxGraphqlApplication` (**Run As → Spring Boot App**).
   - Hoặc chạy bằng dòng lệnh:
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```
3. Ứng dụng chạy tại cổng **`8083`** và tự tạo sẵn 3 danh mục + 6 sản phẩm mẫu ở lần chạy đầu tiên để dễ kiểm thử.

---

## 3. Các đường dẫn kiểm thử chính

| Chức năng | Đường dẫn |
| --- | --- |
| **Trang Home (GraphQL: giá thấp → cao & lọc theo Category)** | `http://localhost:8083/` |
| **Mục 5 — GraphQL CRUD + Tìm kiếm + Phân trang Category** | `http://localhost:8083/graphql/categories` |
| **Mục 5 — GraphQL CRUD + Tìm kiếm + Phân trang Product** | `http://localhost:8083/graphql/products` |
| **Mục 4 — REST API + AJAX CRUD Category (có upload icon)** | `http://localhost:8083/rest/categories` |
| **Mục 4 — REST API + AJAX CRUD Product (có upload ảnh)** | `http://localhost:8083/rest/products` |
| **GraphiQL Playground (test trực tiếp GraphQL)** | `http://localhost:8083/graphiql` |
| **Swagger 3 UI (test trực tiếp REST API)** | `http://localhost:8083/swagger-ui/index.html` |

---

## 4. Chạy kiểm thử tự động (Integration Test)

```powershell
.\mvnw.cmd test
```
