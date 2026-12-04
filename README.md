# Lab 1 và Lab 2 - Quản lý vận chuyển/giao hàng

Repository được sắp xếp theo cấu trúc `backend/` và `frontend/` như sơ đồ dự án:

```text
backend/
├── product-service/       # Lab 1 Product + Lab 2 Customer
├── order-service/         # Lab 1 Order + Lab 2 Delivery
├── assignment-service/
├── driver-service/
├── employee-service/
├── payment-service/
├── delivery-management/   # Ứng dụng Spring Boot đơn khối bổ sung
└── support/
    ├── database/
    ├── docs/
    ├── docker/
    └── postman/
frontend/
├── admin/                 # Giao diện quản lý Lab 2
└── client/                # Giao diện Lab 1
```

Trong hai service chính, mã Lab 2 theo các layer Java như trong sơ đồ:

```text
product-service/src/main/java/com/example/customerservice/
├── config/
├── controller/
├── entity/
├── repository/
└── service/

order-service/src/main/java/com/example/deliveryservice/
├── controller/
├── entity/
├── repository/
└── service/
```

Các package Lab 1 cũ `product_service` và `order_service` được giữ riêng để không làm hỏng bài Lab 1.

## Lab 1

- Product Service: cổng `8081`, API `/api/products`.
- Order Service: cổng `8082`, API `/api/orders`; gọi Product Service qua HTTP.
- Giao diện client: mở [frontend/client/index.html](./frontend/client/index.html) bằng Live Server.

Chạy Product Service:

```powershell
Set-Location D:\DangVanQuyen_microservices\backend\product-service
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.main-class=product_service.ProductServiceApplication"
```

Chạy Order Service trong terminal khác:

```powershell
Set-Location D:\DangVanQuyen_microservices\backend\order-service
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.main-class=order_service.OrderServiceApplication"
```

## Lab 2 - Sáu microservice

| Service | Thư mục | Port | Database |
| --- | --- | ---: | --- |
| Customer | `backend/product-service` | 8081 | `deliverymanagementdb` |
| Delivery | `backend/order-service` | 8082 | `deliverymanagementdb` |
| Driver | `backend/driver-service` | 8083 | `driver_db` |
| Assignment | `backend/assignment-service` | 8084 | `assignment_db` |
| Payment | `backend/payment-service` | 8085 | `payment_db` |
| Employee | `backend/employee-service` | 8086 | `employee_db` |

Yêu cầu Java 21. Mỗi service có Maven Wrapper. Chạy `.\mvnw.cmd spring-boot:run` tại thư mục service tương ứng; hai module Product và Order chọn Customer/Delivery làm main class mặc định cho Lab 2.

Mở [giao diện quản lý Lab 2](./frontend/admin/lab2.html) bằng Live Server. Giao diện có đăng nhập demo, CRUD, tạo/theo dõi/hủy đơn, phân công tài xế, cập nhật kết quả giao, đánh giá, thống kê, thanh toán mô phỏng và đối soát COD.

Tài khoản Admin demo mặc định: `admin@delivery.local` / `admin12345`. Đổi bằng `DEMO_ADMIN_EMAIL` và `DEMO_ADMIN_PASSWORD` trước khi dùng chung. Phân vai giao diện chỉ phục vụ demo; API chưa có middleware phân quyền. Không tích hợp cổng thanh toán thật.

## MySQL

Customer và Delivery dùng chung database `deliverymanagementdb`; các bảng Lab 2 có tiền tố `lab2_` để không va chạm với bảng của ứng dụng đơn khối. Các service Driver, Assignment, Payment và Employee dùng database riêng.

Với XAMPP/MySQL local, khởi động database, thay hai giá trị `REPLACE_WITH_...` trong [script cấp quyền](./backend/support/database/lab2-customer-delivery.sql) bằng mật khẩu riêng rồi chạy script bằng tài khoản quản trị. Trước khi chạy từng service, đặt biến `CUSTOMER_DB_PASSWORD`, `DELIVERY_DB_PASSWORD` tương ứng bằng đúng mật khẩu vừa chọn. Các service Driver, Assignment, Payment và Employee dùng biến cùng tên được khai báo trong `backend/.env.example`. Không đưa mật khẩu thật vào GitHub.

Có thể dùng Docker Compose thay cho MySQL local. Chạy từ thư mục `backend`:

```powershell
Set-Location D:\DangVanQuyen_microservices\backend
Copy-Item .env.example .env
# Sửa các giá trị placeholder trong .env trước khi chạy
docker compose up -d
```

Không chạy container Compose cùng lúc với MySQL local đang chiếm cổng 3306. File `.env` chứa cấu hình local và đã bị Git bỏ qua; không tải file này lên GitHub. Chỉ chia sẻ file mẫu `.env.example`, sau khi kiểm tra không có mật khẩu thật. Spring Boot không tự đọc file `.env`; cần đặt các biến database trong terminal trước khi chạy service.

## Tài liệu và kiểm thử

- Báo cáo Lab 2: [backend/support/docs/lab2-analysis-report.md](./backend/support/docs/lab2-analysis-report.md).
- Postman collection: [backend/support/postman/lab2-customer-delivery.postman_collection.json](./backend/support/postman/lab2-customer-delivery.postman_collection.json). Import và chạy tuần tự sau khi hai service cùng database hoạt động. Collection tạo dữ liệu thử mới; xóa các bản ghi `lab2_*` nếu không cần giữ lại.
- SQL thiết lập MySQL: [backend/support/database/](./backend/support/database/).

Chạy `.\mvnw.cmd clean test` riêng trong thư mục từng service. Các kiểm thử service dùng H2 trong bộ nhớ. Ứng dụng Spring Boot đơn khối Java 17 nằm ở [backend/delivery-management/](./backend/delivery-management/); hướng dẫn riêng ở [README](./backend/delivery-management/README.md).

## Lab 3 - Giao tiếp Microservices và ReactJS

Lab 3 tiếp tục trên nhánh `DangVanQuyen_microservice_lab03`, sử dụng quy trình giao hàng giữa Customer Service (8081) và Delivery Service (8082). Delivery Service xác minh khách hàng bằng RestClient trước khi tạo hoặc cập nhật đơn; API sử dụng DTO, validation và lỗi JSON thống nhất. Các service cho phép CORS từ `http://localhost:5173` theo cấu hình tập trung.

Tạo dữ liệu thử bằng [backend/support/database/lab3-sample-data.sql](./backend/support/database/lab3-sample-data.sql) sau khi hai service đã khởi động ít nhất một lần để tạo bảng. Script có thể chạy lại và thêm 5 khách hàng cùng 5 đơn giao thử.

Chạy frontend ReactJS:

```powershell
Set-Location D:\DangVanQuyen_microservices\frontend
Copy-Item .env.example .env
npm install
npm run dev
```

Mở địa chỉ `http://localhost:5173`. Trang `/` tạo đơn giao hàng, `/track` tra cứu vận đơn; `/admin` hiển thị tổng quan. Admin có CRUD khách hàng, đơn giao hàng, tài xế, phân công, thanh toán/COD và nhân viên; các nghiệp vụ cập nhật trạng thái dùng API tương ứng. Cấu hình URL của cả sáu service nằm trong `frontend/.env.example`; có thể đổi theo môi trường chạy.

## Lab 4 - Giao tiếp bất đồng bộ với RabbitMQ

Lab 4 tiếp tục trên nhánh `DangVanQuyen_microservice_lab04`. Delivery Service (`8082`) có endpoint so sánh xử lý đồng bộ và `@Async`, cùng hai ví dụ gửi message String/JSON qua RabbitMQ. Khi tạo đơn giao hàng thật, Delivery Service phát sự kiện JSON sau khi transaction lưu đơn đã commit; Assignment Service nhận sự kiện, xác minh đơn qua RestClient, rồi phân công tài xế đang hoạt động và cập nhật trạng thái đơn. Nếu chưa có tài xế phù hợp, trạng thái đơn chuyển thành `ASSIGNMENT_PENDING` để quản trị viên xử lý sau.

RabbitMQ cần chạy trên máy cục bộ tại cổng AMQP `5672`; giao diện quản trị mặc định ở `http://localhost:15672` (đăng nhập mặc định `guest` / `guest`, chỉ dùng trên máy local). Có thể chạy RabbitMQ từ PowerShell bằng lệnh sau và để terminal mở:

```powershell
Set-Location "C:\Program Files\RabbitMQ Server\rabbitmq_server-4.4.1\sbin"
.\rabbitmq-server.bat
```

RabbitMQ Management Plugin cung cấp giao diện theo dõi Queue, Exchange, Binding và message. Các thông tin kết nối có thể đổi qua `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USERNAME` và `RABBITMQ_PASSWORD`. Không mở cổng RabbitMQ hoặc tài khoản `guest` ra mạng công cộng.

Các endpoint demo của Delivery Service:

| Method | URL | Nội dung |
| --- | --- | --- |
| `POST` | `http://localhost:8082/api/demo/order/synchronous` | Mô phỏng xử lý đơn 1 giây và email đồng bộ 5 giây |
| `POST` | `http://localhost:8082/api/demo/order/asynchronous` | Mô phỏng email `@Async`; client không chờ tác vụ 5 giây |
| `POST` | `http://localhost:8082/api/demo/order` | Gửi message String đến `email.queue` |
| `POST` | `http://localhost:8082/api/demo/order/json` | Gửi JSON đến `email.json.queue` |

Body mẫu cho endpoint JSON:

```json
{
  "recipient": "student@example.com",
  "subject": "Xác nhận đơn giao hàng",
  "message": "Đơn giao hàng của bạn đã được tiếp nhận."
}
```

Luồng nghiệp vụ dùng Topic Exchange `delivery.events`, Routing Key `delivery.assignment.requested` và Queue bền vững `assignment.requested.queue`. Message lỗi sau các lần thử lại được chuyển vào `assignment.requested.dlq` qua Dead Letter Exchange `delivery.events.dlx`. Khi dừng Assignment Service, message được giữ trong Queue và tiếp tục xử lý khi Consumer khởi động lại. Service cần MySQL theo cấu hình Lab 2/3; quy trình phân công tự động cần thêm Assignment Service (`8084`) và Driver Service (`8083`).
