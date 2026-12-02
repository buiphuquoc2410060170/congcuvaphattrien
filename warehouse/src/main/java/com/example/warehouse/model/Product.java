package com.example.warehouse.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Mã sản phẩm không được để trống")
    @Column(unique = true)
    private String code;

    @NotBlank(message = "Tên sản phẩm không được để trống")
    private String name;

    private String unit;

    @NotNull(message = "Vui lòng nhập đơn giá")
    @DecimalMin(value = "0", message = "Đơn giá không được âm")
    @Column(precision = 15, scale = 2)
    private BigDecimal price;

    @Min(value = 0, message = "Số lượng không được âm")
    private int quantity;

    @Min(value = 0, message = "Mức tồn tối thiểu không được âm")
    private int minStock;

    @ManyToOne
    private Category category;

    @ManyToOne
    private Supplier supplier;

    /** Tồn kho đã chạm hoặc thấp hơn mức tối thiểu. */
    public boolean isLowStock() { return quantity <= minStock; }

    /** Giá trị tồn = đơn giá x số lượng. */
    public BigDecimal getStockValue() {
        return price == null ? BigDecimal.ZERO : price.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public int getMinStock() { return minStock; }
    public void setMinStock(int minStock) { this.minStock = minStock; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public Supplier getSupplier() { return supplier; }
    public void setSupplier(Supplier supplier) { this.supplier = supplier; }
}
