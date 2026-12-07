# Spring Boot CRUD REST API (Category & Product) + Swagger 3

Project thực hiện **Mục 2** (Xây dựng CRUD RESTful API cho `Category` kèm upload file ảnh `icon`) và **Mục 3** (Cấu hình **Swagger 3 / OpenAPI 3**) trên Spring Boot.

---

## 1. Công nghệ & Phiên bản sử dụng

| Thành phần | Phiên bản |
| --- | --- |
| **Java** | 21 (tương thích JDK 21+) |
| **Spring Boot** | 4.2.0 |
| **Spring Web MVC & Spring Data JPA** | Theo BOM Spring Boot 4.2.0 |
| **Swagger 3 / OpenAPI 3 (`springdoc-openapi-starter-webmvc-ui`)** | 3.2.1 |
| **Apache Commons IO (`commons-io`)** | 2.18.0 |
| **Database** | Microsoft SQL Server (`mssql-jdbc`) & H2 (cho unit/integration test) |
| **Lombok** | Theo BOM Spring Boot 4.2.0 |
| **Build Tool** | Maven Wrapper (`mvnw` / `mvnw.cmd`) |

---

## 2. Cấu trúc project chính

```text
springboot-api-crud/
├── src/main/java/vn/iotstar/
│   ├── SpringbootApiCrudApplication.java      # Khởi chạy ứng dụng & khởi tạo thư mục storage
│   ├── config/
│   │   ├── OpenApiConfig.java                 # Cấu hình thông tin Swagger 3 / OpenAPI 3
│   │   ├── StorageProperties.java             # Đọc cấu hình storage.location từ application.properties
│   │   └── WebConfig.java                     # Ánh xạ tài nguyên tĩnh /uploads/**
│   ├── Controller/api/
│   │   └── CategoryAPIController.java         # REST API CRUD Category (/api/category)
│   ├── entity/
│   │   ├── Category.java                      # Entity bảng Categories (1 - N Products)
│   │   └── Product.java                       # Entity bảng Products (N - 1 Category)
│   ├── Exception/
│   │   ├── StorageException.java
│   │   └── StorageFileNotFoundException.java
│   ├── model/
│   │   └── Response.java                      # Format JSON trả về { status, message, body }
│   ├── repository/
│   │   ├── CategoryRepository.java
│   │   └── ProductRepository.java
│   └── service/
│       ├── ICategoryService.java
│       ├── CategoryServiceImpl.java
│       ├── IStorageService.java
│       └── FileSystemStorageServiceImpl.java  # Lưu trữ file upload vào thư mục uploads/
├── src/main/resources/
│   └── application.properties                 # Cấu hình cổng, SQL Server, Multipart, Swagger 3
└── src/test/java/vn/iotstar/
    └── SpringbootApiCrudApplicationTests.java # Kiểm thử tự động CRUD API + Swagger 3 (H2)
```

---

## 3. Yêu cầu môi trường & Cấu hình Database

1. Cài đặt **JDK 21 trở lên** và **Microsoft SQL Server** (cổng mặc định `1433`).
2. Tạo database trống trên SQL Server tên **`webst_api`**:
   ```sql
   CREATE DATABASE webst_api;
   ```
3. Mở file `src/main/resources/application.properties` và cập nhật lại `username` / `password` SQL Server phù hợp với máy chạy (nếu khác mặc định):
   ```properties
   server.port=8082

   spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=webst_api;encrypt=true;trustServerCertificate=true;characterEncoding=UTF-8
   spring.datasource.username=sa
   spring.datasource.password=<mật_khẩu_sql_server_của_bạn>

   spring.jpa.hibernate.ddl-auto=update
   storage.location=uploads
   ```
   > Khi chạy ứng dụng lần đầu, Hibernate sẽ tự động tạo 2 bảng `Categories` và `Products`, đồng thời `CommandLineRunner` sẽ tự động tạo thư mục `uploads/`.

---

## 4. Hướng dẫn chạy ứng dụng

### Cách 1: Chạy trên Spring Tools for Eclipse (STS) / IntelliJ IDEA
1. Import project dưới dạng **Existing Maven Project** (chọn thư mục `springboot-api-crud`).
2. Đảm bảo IDE đã cài plugin **Lombok** và chọn **JDK 21+**.
3. Chạy class `vn.iotstar.SpringbootApiCrudApplication` (**Run As → Spring Boot App**).

### Cách 2: Chạy bằng dòng lệnh (PowerShell / Terminal)
```powershell
cd springboot-api-crud
.\mvnw.cmd spring-boot:run
```
*(Trên Linux/macOS dùng `./mvnw spring-boot:run`.)*

Khi ứng dụng khởi động thành công, server sẽ chạy tại cổng **`8082`**.

---

## 5. Hướng dẫn kiểm thử API trên Swagger 3 UI

Truy cập trình duyệt tại:
- **Swagger 3 UI:** `http://localhost:8082/swagger-ui/index.html` (hoặc `http://localhost:8082/swagger-ui.html`)
- **OpenAPI 3 JSON:** `http://localhost:8082/v3/api-docs`

### Danh sách API trong `category-api-controller`

| Method | Endpoint | Mô tả | Tham số |
| --- | --- | --- | --- |
| `GET` | `/api/category` | Lấy toàn bộ danh sách Category | Không |
| `POST` | `/api/category/getCategory` | Lấy chi tiết 1 Category theo ID | `id` (query/form) |
| `POST` | `/api/category/addCategory` | Thêm mới Category (có upload `icon`) | `categoryName`, `icon` (`multipart/form-data`, tùy chọn) |
| `PUT` | `/api/category/updateCategory` | Cập nhật Category (giữ `icon` cũ nếu không gửi file mới) | `categoryId`, `categoryName`, `icon` (`multipart/form-data`, tùy chọn) |
| `DELETE` | `/api/category/deleteCategory` | Xóa Category theo ID | `categoryId` |

### Quy trình test nhanh trên Swagger UI
1. Mở **`POST /api/category/addCategory`** → bấm **Try it out** → nhập `categoryName` (vd: `Quần Áo Trẻ Em`), chọn 1 file ảnh ở mục `icon` → bấm **Execute** → nhận HTTP `200`, file ảnh được lưu vào thư mục `uploads/` với tên `p<UUID>.<ext>`.
2. Mở **`GET /api/category`** → bấm **Execute** → kiểm tra danh sách trả về có Category vừa tạo.
3. Mở **`POST /api/category/getCategory`** → nhập `id` → kiểm tra trả về đúng đối tượng (nhập ID không tồn tại trả về HTTP `404`).
4. Mở **`PUT /api/category/updateCategory`** → nhập `categoryId`, đổi `categoryName` (có thể bỏ trống `icon` để kiểm tra cơ chế giữ nguyên ảnh cũ) → bấm **Execute**.
5. Mở **`DELETE /api/category/deleteCategory`** → nhập `categoryId` → bấm **Execute** → kiểm tra Category đã bị xóa.

---

## 6. Chạy kiểm thử tự động (Integration Test)

Project có sẵn bộ test tự động sử dụng **H2 in-memory database** (không cần kết nối SQL Server) kiểm tra toàn bộ 5 API CRUD Category, upload file và Swagger 3:

```powershell
.\mvnw.cmd test
```
