package com.example.warehouse.repository;

import com.example.warehouse.model.StockTransaction;
import com.example.warehouse.model.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {

    List<StockTransaction> findAllByOrderByCreatedAtDesc();

    List<StockTransaction> findByTypeOrderByCreatedAtDesc(TransactionType type);

    List<StockTransaction> findTop5ByOrderByCreatedAtDesc();
}
