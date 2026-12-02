package com.example.warehouse.service;

import com.example.warehouse.model.Product;
import com.example.warehouse.model.StockTransaction;
import com.example.warehouse.model.TransactionType;
import com.example.warehouse.repository.ProductRepository;
import com.example.warehouse.repository.StockTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class StockService {

    private final ProductRepository productRepo;
    private final StockTransactionRepository txRepo;

    public StockService(ProductRepository productRepo, StockTransactionRepository txRepo) {
        this.productRepo = productRepo;
        this.txRepo = txRepo;
    }

    /**
     * Ghi nhận phiếu nhập / xuất và cập nhật tồn kho trong cùng một transaction.
     * Nếu lỗi (ví dụ xuất quá tồn) thì toàn bộ thay đổi được hoàn tác.
     */
    @Transactional
    public void record(TransactionType type, Long productId, int quantity, BigDecimal unitPrice, String note) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0");
        }
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm"));

        if (type == TransactionType.OUT) {
            if (product.getQuantity() < quantity) {
                throw new IllegalArgumentException("Không đủ tồn kho. Hiện còn "
                        + product.getQuantity() + " " + (product.getUnit() == null ? "" : product.getUnit()));
            }
            product.setQuantity(product.getQuantity() - quantity);
        } else {
            product.setQuantity(product.getQuantity() + quantity);
        }
        productRepo.save(product);

        StockTransaction tx = new StockTransaction();
        tx.setType(type);
        tx.setProduct(product);
        tx.setQuantity(quantity);
        tx.setUnitPrice(unitPrice != null ? unitPrice : product.getPrice());
        tx.setNote(note == null ? null : note.trim());
        tx.setCreatedAt(LocalDateTime.now());
        txRepo.save(tx);
    }

    public List<StockTransaction> history(TransactionType type) {
        return type == null ? txRepo.findAllByOrderByCreatedAtDesc()
                            : txRepo.findByTypeOrderByCreatedAtDesc(type);
    }

    public List<StockTransaction> recent() {
        return txRepo.findTop5ByOrderByCreatedAtDesc();
    }
}
