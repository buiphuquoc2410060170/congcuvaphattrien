# Hệ thống quản lý kho (Spring Boot)

Yêu cầu: JDK 17 trở lên, IntelliJ IDEA (hoặc Maven).

## Chạy
- IntelliJ: File > Open > chọn thư mục `warehouse` (có pom.xml) > chạy `WarehouseApplication`.
- Terminal: `mvn spring-boot:run`  (cần cài Maven: `brew install maven`)

Mở http://localhost:8080 — dữ liệu mẫu tự nạp ở lần chạy đầu.
CSDL H2 lưu ở thư mục `./data`; xem tại http://localhost:8080/h2-console
(JDBC URL: `jdbc:h2:file:./data/warehouse`, user `sa`, mật khẩu để trống).
Muốn đặt lại dữ liệu: dừng ứng dụng và xóa thư mục `data`.
## Chạy bằng Docker
```bash
cd warehouse
docker build -t warehouse-app .
docker run -d --name warehouse-app -p 8080:8080 -v "${PWD}/data:/app/data" warehouse-app
```