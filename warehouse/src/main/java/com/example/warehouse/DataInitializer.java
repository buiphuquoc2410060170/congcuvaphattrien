package com.example.warehouse;

import com.example.warehouse.model.*;
import com.example.warehouse.repository.CategoryRepository;
import com.example.warehouse.repository.ProductRepository;
import com.example.warehouse.repository.SupplierRepository;
import com.example.warehouse.service.StockService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Nạp dữ liệu mẫu ở lần chạy đầu tiên (khi CSDL còn trống). */
@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final StockService stockService;

    public DataInitializer(CategoryRepository categoryRepository, SupplierRepository supplierRepository,
                           ProductRepository productRepository, StockService stockService) {
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.stockService = stockService;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) return;

        Category dienTu = category("Điện tử", "Thiết bị và phụ kiện điện tử");
        Category vanPhong = category("Văn phòng phẩm", "Giấy, bút, dụng cụ văn phòng");
        Category giaDung = category("Gia dụng", "Đồ dùng gia đình");

        Supplier s1 = supplier("Công ty TNHH An Phát", "0901234567", "Quận 1, TP.HCM");
        Supplier s2 = supplier("Công ty CP Hoàng Long", "0912345678", "Quận Cầu Giấy, Hà Nội");

        Product chuot = product("SP001", "Chuột không dây", "Cái", 350000, 50, 10, dienTu, s1);
        Product banPhim = product("SP002", "Bàn phím cơ", "Cái", 890000, 8, 10, dienTu, s1);
        Product giay = product("SP003", "Giấy A4 Double A", "Ram", 85000, 120, 30, vanPhong, s2);
        product("SP004", "Bút bi Thiên Long", "Hộp", 45000, 5, 20, vanPhong, s2);
        product("SP005", "Nồi cơm điện 1.8L", "Cái", 1250000, 15, 5, giaDung, s1);

        stockService.record(TransactionType.IN, banPhim.getId(), 20, null, "Nhập hàng đầu tháng");
        stockService.record(TransactionType.OUT, chuot.getId(), 5, null, "Xuất bán cho khách lẻ");
        stockService.record(TransactionType.OUT, giay.getId(), 10, null, "Xuất cho phòng hành chính");
    }

    private Category category(String name, String description) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(description);
        return categoryRepository.save(c);
    }

    private Supplier supplier(String name, String phone, String address) {
        Supplier s = new Supplier();
        s.setName(name);
        s.setPhone(phone);
        s.setAddress(address);
        return supplierRepository.save(s);
    }

    private Product product(String code, String name, String unit, long price, int quantity, int minStock,
                            Category category, Supplier supplier) {
        Product p = new Product();
        p.setCode(code);
        p.setName(name);
        p.setUnit(unit);
        p.setPrice(BigDecimal.valueOf(price));
        p.setQuantity(quantity);
        p.setMinStock(minStock);
        p.setCategory(category);
        p.setSupplier(supplier);
        return productRepository.save(p);
    }
}
