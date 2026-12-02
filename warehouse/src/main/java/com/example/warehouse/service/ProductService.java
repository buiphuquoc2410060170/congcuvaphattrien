package com.example.warehouse.service;

import com.example.warehouse.model.Product;
import com.example.warehouse.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    public List<Product> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return repo.findAll(Sort.by("name"));
        }
        String k = keyword.trim();
        return repo.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(k, k);
    }

    public Product get(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm có id = " + id));
    }

    public Product save(Product product) {
        return repo.save(product);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    public List<Product> lowStock() {
        return repo.findLowStock();
    }

    public long totalQuantity() {
        return repo.findAll().stream().mapToLong(Product::getQuantity).sum();
    }

    public BigDecimal totalValue() {
        return repo.findAll().stream()
                .map(Product::getStockValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
