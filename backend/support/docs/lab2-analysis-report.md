# Báo cáo Lab 2: Hệ thống quản lý vận chuyển và giao hàng

## 1. Đề tài và phạm vi

Đề tài xây dựng hệ thống REST API quản lý khách hàng và đơn giao hàng theo hướng microservice. Phạm vi Lab 2 tập trung vào Customer Service và Delivery Service; Driver, Assignment, Payment và Employee là các phần mở rộng của workspace.

## 2. Thiết kế và trách nhiệm

| Service | Cổng | Database | Trách nhiệm |
| --- | ---: | --- | --- |
| Customer Service | 8081 | `deliverymanagementdb` | Hồ sơ, đăng ký/đăng nhập, địa chỉ khách hàng |
| Delivery Service | 8082 | `deliverymanagementdb` | Đơn giao, mã vận đơn, trạng thái, lịch sử và đánh giá |

Hai service có Repository–Service–Controller riêng. `customerId` trong đơn giao là mã tham chiếu nghiệp vụ; không tạo khóa ngoại SQL giữa các service. Trong database dùng chung cho môi trường Lab 2, các bảng được đặt tiền tố `lab2_` để tránh xung đột với các bảng hiện có của ứng dụng đơn khối.

### Các bảng chính

| Service | Bảng | Nội dung |
| --- | --- | --- |
| Customer | `lab2_customers` | Hồ sơ khách hàng, email duy nhất |
| Customer | `lab2_customer_addresses` | Danh sách địa chỉ đã lưu |
| Delivery | `lab2_deliveries` | Đơn giao, mã vận đơn, khối lượng, phí và trạng thái |
| Delivery | `lab2_delivery_status_events` | Lịch sử trạng thái; có khóa ngoại đến đơn giao |
| Delivery | `lab2_delivery_ratings` | Đánh giá giao hàng; tối đa một đánh giá mỗi đơn |

Một khách hàng có thể lưu nhiều địa chỉ. Một đơn giao có nhiều bản ghi lịch sử trạng thái và tối đa một đánh giá.

## 3. API và quy tắc nghiệp vụ

- Customer CRUD: `/api/customers`; hỗ trợ thêm đăng ký, đăng nhập và quản lý địa chỉ.
- Delivery CRUD: `/api/deliveries`; hỗ trợ tra cứu mã vận đơn, cập nhật trạng thái và đánh giá.
- Email khách hàng không được trùng; mật khẩu đăng ký phải có ít nhất 8 ký tự.
- Khối lượng đơn phải lớn hơn 0; phí mẫu là `15.000 + ceil(kg) × 5.000`.
- Chỉ đơn `PENDING` mới được cập nhật hoặc xóa.
- Chỉ đơn `DELIVERED` mới được đánh giá; điểm từ 1 đến 5 và mỗi đơn chỉ được đánh giá một lần.

## 4. MySQL và cấu hình

Customer và Delivery kết nối đến `localhost:3306/deliverymanagementdb`. Hibernate dùng `ddl-auto=update`; các tài khoản MySQL của service có quyền truy cập database. Đã khởi động XAMPP MariaDB 10.4.32 và xác minh quyền truy cập của hai tài khoản service.

Các bảng được tạo với tiền tố `lab2_`. Sau khi kiểm thử, không còn dữ liệu thử nghiệm trong các bảng giao hàng, lịch sử trạng thái, đánh giá và khách hàng. Script thiết lập quyền: [database/lab2-customer-delivery.sql](../database/lab2-customer-delivery.sql).

## 5. Build và kết quả kiểm thử

Ngày 02-12-2026, các kiểm thử Maven của Customer và Delivery đều thành công:

- Customer Service: 2 kiểm thử thành công.
- Delivery Service: 3 kiểm thử thành công; có regression test xác nhận khi xóa đơn thì các bản ghi lịch sử và đánh giá liên quan cũng được xóa.

Đã khởi động hai service với kết nối MySQL thật và kiểm tra:

- `GET /api/customers` và `GET /api/deliveries` đều trả HTTP 200.
- Các thao tác đăng ký, đăng nhập, liệt kê, xem chi tiết, cập nhật khách hàng, thêm/xóa địa chỉ đều thành công.
- Email trùng bị từ chối với HTTP 409.
- Tạo, liệt kê, xem chi tiết, tra cứu mã vận đơn, cập nhật đơn `PENDING` và chuyển đơn sang `DELIVERED` đều thành công.
- Tạo/xem đánh giá thành công; đánh giá trùng bị từ chối với HTTP 409.
- Yêu cầu đổi trạng thái đơn đã hoàn tất trả HTTP 422.
- Sau khi sửa lỗi, xóa đơn `PENDING` trả HTTP 204; truy vấn lại ID đã xóa trả HTTP 404.
- Dữ liệu kiểm thử được dọn khỏi MySQL và số bản ghi còn lại đã được xác nhận.

Kiểm thử API thực tế ban đầu phát hiện thao tác xóa đơn trả HTTP 500 vì chưa xóa các bản ghi có khóa ngoại trong bảng lịch sử trạng thái. Đã sửa để `DeliveryService` xóa các bản ghi đánh giá và lịch sử liên quan trước khi xóa đơn. Regression test mới và kiểm thử endpoint trên MySQL đều thành công.

[Postman collection](../postman/lab2-customer-delivery.postman_collection.json) được chạy bằng Newman CLI (trình chạy collection của Postman): 20 request, 20 assertion thành công, 0 lỗi. Dữ liệu Customer và Delivery tạo trong quá trình kiểm thử đã được xóa khỏi MySQL và xác nhận không còn.

## 6. Hạn chế và ghi chú

- Máy chủ trong gói XAMPP là MariaDB 10.4.32. Kết nối và API hoạt động, nhưng Hibernate 7 dùng MySQL dialect và hiển thị phiên bản `5.5.5`, kèm cảnh báo về hỗ trợ phiên bản.
- Dùng chung một database phù hợp với môi trường học tập. Khi triển khai thực tế nên tách database/schema theo service và chỉ cấp quyền tối thiểu cần thiết.
- Chạy Postman collection sẽ tạo Customer và đơn `DELIVERED` mới. Dữ liệu kiểm thử vừa chạy đã được dọn; nếu chạy collection lại, hãy xóa dữ liệu không cần giữ.
- Các thay đổi Git chưa được commit hoặc push.

## Kết luận

Customer và Delivery Service đã build thành công, vượt qua kiểm thử H2 và kiểm thử CRUD/nghiệp vụ trên API đang kết nối MySQL thật. Lỗi khóa ngoại khi xóa đơn đã được khắc phục và xác nhận bằng regression test.
