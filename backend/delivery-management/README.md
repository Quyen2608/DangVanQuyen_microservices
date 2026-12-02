# Delivery Management

Ứng dụng REST API quản lý vận chuyển/giao hàng, viết bằng Java 17, Spring Boot 3, Maven, Spring Data JPA, Hibernate, Lombok và MySQL. Dự án được đặt trong thư mục riêng để không thay đổi sáu microservice hiện có ở thư mục gốc.

## Yêu cầu

- JDK 17 trở lên (mã nguồn được Maven biên dịch theo Java 17)
- MySQL Server đang chạy ở cổng `3306`
- Maven Wrapper có sẵn trong dự án

## Cấu hình MySQL

Tạo database một lần bằng MySQL hoặc phpMyAdmin:

```sql
CREATE DATABASE deliverymanagementdb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

Mặc định ứng dụng kết nối `localhost:3306`, username `root`, mật khẩu để trống. Nếu MySQL của bạn có mật khẩu hoặc cấu hình khác, có thể ghi đè bằng biến môi trường:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/deliverymanagementdb?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "mat_khau_mysql"
```

Hibernate được cấu hình `spring.jpa.hibernate.ddl-auto=update`; bảng sẽ được tạo/cập nhật khi ứng dụng kết nối database lần đầu.

## Chạy ứng dụng

Mở terminal tại thư mục `backend\delivery-management`:

```powershell
.\mvnw.cmd spring-boot:run
```

Ứng dụng chạy tại `http://localhost:8080`. Chạy kiểm thử:

```powershell
.\mvnw.cmd test
```

Các bài test dùng H2 trong bộ nhớ nên không cần bật MySQL.

## REST API

| Tài nguyên | Endpoint gốc | Chức năng |
| --- | --- | --- |
| Khách hàng | `/api/customers` | CRUD khách hàng |
| Nhân viên | `/api/employees` | CRUD nhân viên |
| Tài xế | `/api/drivers` | CRUD tài xế và phương tiện |
| Đơn giao hàng | `/api/deliveries` | CRUD đơn, tra cứu `/tracking/{trackingCode}`, cập nhật `/{id}/status` |
| Phân công | `/api/assignments` | CRUD phân công tài xế |
| Thanh toán | `/api/payments` | CRUD thanh toán và cập nhật `/{id}/status` |

Mỗi tài nguyên hỗ trợ `GET` danh sách, `GET /{id}`, `POST`, `PUT /{id}` và `DELETE /{id}`. Các API tạo mới trả mã HTTP `201`; xóa thành công trả `204`. Lỗi được trả dưới dạng JSON cùng mã HTTP phù hợp.

Tạo đơn cần `customerId`, địa chỉ lấy/giao và `weightKg`. Phí mẫu được tính là 15.000đ cộng 5.000đ cho mỗi kg (làm tròn khối lượng lên). Tạo phân công cần `deliveryId` và `driverId`; `employeeId` là tùy chọn. Thanh toán nhận phương thức `ONLINE` hoặc `COD`.

## Cấu trúc mã nguồn

```text
src/main/java/com/example/deliverymanagement/
├── config/
├── controller/
├── dto/
├── entity/
├── repository/
└── service/
```
