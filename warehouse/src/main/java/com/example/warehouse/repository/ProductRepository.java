package com.example.warehouse.repository;

import com.example.warehouse.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByCode(String code);

    List<Product> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(String name, String code);

    @Query("select p from Product p where p.quantity <= p.minStock order by p.quantity")
    List<Product> findLowStock();

    long countByCategoryId(Long categoryId);

    long countBySupplierId(Long supplierId);
}
