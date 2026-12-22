# CLAUDE.md — Hệ thống Quản lý kho (warehouse)

## 1. Công nghệ & môi trường
- Ngôn ngữ & Framework: Java 17+ (chạy trên JDK 21), Spring Boot 3.3.5, Spring MVC, Spring Data JPA (Hibernate), Bean Validation, Thymeleaf, HTML5, Bootstrap 5 (CDN).
- Cơ sở dữ liệu: H2 Database chế độ file, lưu dữ liệu bền vững tại thư mục `./data` (`application.properties`, `ddl-auto=update`).
- Công cụ build & IDE: Maven (`pom.xml`), IntelliJ IDEA / VS Code.
- Kiểm thử: JUnit 5 qua `spring-boot-starter-test` (scope `test`, cần khai báo trong `pom.xml` nếu chưa có), chạy bằng `mvn test`.
- Phạm vi hiện tại: 1 kho, 1 nhân viên kho (thủ kho), giao diện tiếng Việt, chưa có đăng nhập/phân quyền.

## 2. Cấu trúc thư mục & chuẩn đặt tên
- Thư mục ứng dụng chính: `warehouse/`
  - `src/main/java/com/example/warehouse/WarehouseApplication.java`
  - `src/main/java/com/example/warehouse/DataInitializer.java`
  - `src/main/java/com/example/warehouse/controller/`: `HomeController.java`, `ProductController.java`, `CategoryController.java`, `SupplierController.java`, `StockController.java`
  - `src/main/java/com/example/warehouse/service/`: `ProductService.java`, `StockService.java`, `SupplierService.java`, `StockException.java`, `SupplierException.java`
  - `src/main/java/com/example/warehouse/repository/`: `ProductRepository.java`, `CategoryRepository.java`, `SupplierRepository.java`, `StockTransactionRepository.java`
  - `src/main/java/com/example/warehouse/model/`: `Product.java`, `Category.java`, `Supplier.java`, `StockTransaction.java`, `TransactionType.java`
  - `src/main/resources/application.properties`
  - `src/main/resources/templates/`: `index.html`, `fragments/layout.html`, `categories/form.html`, `categories/list.html`, `products/form.html`, `products/list.html`, `stock/form.html`, `stock/history.html`, `suppliers/form.html`, `suppliers/list.html`
  - `src/test/java/com/example/warehouse/service/`: `StockServiceTest.java`, `SupplierServiceTest.java`
- Quy ước đặt tên:
  - Class / Entity / Controller / Service / Repository / Exception: `PascalCase` (ví dụ `SupplierService`, `StockException`).
  - Biến, thuộc tính, phương thức: `camelCase` (ví dụ `findByIdForUpdate`, `isNameTaken`).
  - Hằng số: `UPPER_SNAKE_CASE` (ví dụ `PHONE_REGEX`).
  - Đường dẫn màn hình: `/`, `/products`, `/products/new`, `/categories`, `/suppliers`, `/suppliers/new`, `/suppliers/edit/{id}`, `/stock/in`, `/stock/out`, `/stock/history`.
  - Lớp test đặt tên `<TênLớp>Test`, nằm cùng package với lớp được kiểm thử.

## 3. Kiến trúc phân lớp (bắt buộc giữ nguyên)
- **Controller**: nhận request, gắn `@Valid`/`BindingResult`, gọi Service, chọn view hoặc redirect. Không viết logic nghiệp vụ, không gọi Repository trực tiếp cho các nghiệp vụ có quy tắc (nhập/xuất kho, nhà cung cấp).
- **Service**: chứa toàn bộ quy tắc nghiệp vụ và `@Transactional`; ném `StockException` / `SupplierException` với thông báo tiếng Việt khi vi phạm quy tắc.
- **Repository**: chỉ truy vấn dữ liệu (Spring Data JPA).
- **Model**: Entity và ràng buộc Bean Validation; chuẩn hóa dữ liệu đầu vào đặt trong setter của Entity (xem mục 4, FR07).
- Hàm chỉ đọc dùng `@Transactional(readOnly = true)`; hàm ghi dùng `@Transactional`.

## 4. Quy tắc nghiệp vụ bắt buộc (FR01 - FR08)
1. **FR01 — Không cho tồn kho âm**: Xuất kho không được lớn hơn số lượng tồn hiện tại; nếu vượt quá phải từ chối, không ghi phiếu, không đổi tồn, và báo lỗi tiếng Việt nêu rõ số còn và số yêu cầu xuất. Khi nhập phải chống tràn `int` (tồn sau nhập không vượt `Integer.MAX_VALUE`).
2. **FR02 — Số lượng nhập/xuất > 0**: Số lượng ở phiếu nhập kho hoặc xuất kho phải là số nguyên lớn hơn 0. Thiếu, rỗng, không phải số hoặc quá lớn đều phải trả thông báo tiếng Việt (không để lộ trang lỗi 400/500 mặc định). Đơn giá nếu nhập phải không âm.
3. **FR03 — Cập nhật tồn kho**: Tồn kho chỉ thay đổi qua phiếu nhập/xuất (trừ tồn đầu kỳ khi tạo mới sản phẩm); không sửa trực tiếp tồn kho khi cập nhật sản phẩm.
4. **FR04 — Cảnh báo sắp hết hàng**: Sản phẩm sắp hết khi `tồn <= tồn tối thiểu`.
5. **FR05 — Ràng buộc xóa**:
   - Không xóa danh mục còn sản phẩm.
   - Không xóa sản phẩm đã phát sinh phiếu nhập/xuất.
   - Không xóa nhà cung cấp còn sản phẩm tham chiếu: từ chối, giữ nguyên dữ liệu, thông báo nêu số sản phẩm đang gắn và gợi ý chuyển sản phẩm sang nhà cung cấp khác.
6. **FR06 — Tính nhất quán giao dịch**: Ghi phiếu và cập nhật tồn kho phải thực hiện trong cùng một transaction (`StockService.record`). Đọc sản phẩm bằng `ProductRepository.findByIdForUpdate` (khóa `PESSIMISTIC_WRITE`) để hai phiếu xuất đồng thời không ghi đè tồn của nhau. Không dùng `@Version` vì `ddl-auto=update` thêm cột mới có giá trị null cho dữ liệu cũ trong file H2. Xóa nhà cung cấp: đếm sản phẩm, xóa và `flush()` trong cùng một transaction; vẫn bắt `DataIntegrityViolationException` làm lớp bảo vệ cuối.
7. **FR07 — Dữ liệu nhà cung cấp** (`Supplier`):
   - Tên: bắt buộc, tối đa 150 ký tự, **không trùng** (không phân biệt hoa/thường) với nhà cung cấp khác.
   - Điện thoại: tùy chọn; nếu có phải đúng định dạng Việt Nam sau chuẩn hóa — di động `0[35789]` + 8 số (10 số), cố định `02` + 9 số (11 số).
   - Địa chỉ: tùy chọn; nếu có phải dài 5–255 ký tự và chứa ít nhất một chữ hoặc số.
   - Chuẩn hóa trong setter trước khi validate: cắt khoảng trắng đầu/cuối, gộp khoảng trắng liên tiếp, chuỗi rỗng thành `null`; số điện thoại bỏ dấu cách, `.`, `-`, `(`, `)` và đổi đầu `+84` / `0084` thành `0`.
   - Lưu thành công phải báo "Đã thêm nhà cung cấp …" hoặc "Đã cập nhật nhà cung cấp …".
8. **FR08 — Thông báo tiếng Việt xuyên suốt**: Mọi thông báo lỗi/thành công hiển thị cho người dùng (validation, nghiệp vụ, không tìm thấy, dữ liệu sai kiểu) phải bằng tiếng Việt, rõ ràng, qua fragment `messages` hoặc `th:errors` trên từng ô. Id không tồn tại phải chuyển về danh sách kèm cảnh báo, không để lỗi 500.

## 5. Quy ước giao diện
- Bootstrap 5 (CDN) và thanh điều hướng dùng chung qua `fragments/layout.html` (`head(title)`, `navbar(active)`, `messages`).
- Trang danh sách: bảng `table table-bordered table-hover align-middle`, nút `+ Thêm …` góc phải, cột Thao tác có `Sửa` / `Xóa`; ô dữ liệu trống hiển thị "—"; xóa luôn có hộp xác nhận nêu tên đối tượng (truyền tên qua thuộc tính `data-*`, không nối chuỗi trực tiếp vào JavaScript).
- Biểu mẫu: lỗi từng ô hiển thị bằng `th:errorclass="is-invalid"` và `invalid-feedback`; lỗi nghiệp vụ chung hiển thị bằng fragment `messages`.

## 6. Kiểm thử
- Mỗi quy tắc FR01–FR08 phải có ít nhất một test trong `src/test/java` hoặc một bước kiểm thử thủ công được ghi lại.
- Các tình huống tối thiểu: số lượng ≤ 0 hoặc thiếu; xuất vượt tồn (tồn và số phiếu không đổi); nhập rồi xuất về 0; nhập quá lớn không tràn số; tên nhà cung cấp trùng khác hoa/thường; điện thoại/địa chỉ sai định dạng; chuẩn hóa khoảng trắng và `+84`; xóa nhà cung cấp còn sản phẩm bị từ chối, hết sản phẩm thì xóa được; mở `/suppliers/edit/{id}` với id không tồn tại.
- Chạy `mvn test` và chạy thử ứng dụng cục bộ trước khi commit.

## 7. Nguyên tắc làm việc (Human-in-the-loop)
- Giữ kiến trúc phân lớp Controller – Service – Repository – Model.
- Mọi mã nguồn/đề xuất từ AI phải được đọc lại, chạy thử cục bộ trên IntelliJ IDEA / VS Code và kiểm thử thủ công trước khi commit lên nhánh làm việc (`thang`).
- Khi giao việc cho Claude: đính kèm `CLAUDE.md` và các file liên quan, yêu cầu đọc code hiện trạng và nêu điểm thiếu trước khi sửa, nêu rõ các giả định, và đặt file đúng đường dẫn trong cấu trúc ở mục 2.
- Khi thêm file mới (Service, Exception, test…), cập nhật lại mục 2 của tệp này.
- Lưu lại minh chứng (ảnh chụp, video, nhật ký trao đổi với Claude) cho báo cáo chương Claude.
