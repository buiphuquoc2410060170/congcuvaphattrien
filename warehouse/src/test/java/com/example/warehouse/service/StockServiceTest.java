package com.example.warehouse.service;

import com.example.warehouse.model.Product;
import com.example.warehouse.model.StockTransaction;
import com.example.warehouse.model.TransactionType;
import com.example.warehouse.repository.ProductRepository;
import com.example.warehouse.repository.StockTransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private ProductRepository productRepo;

    @Mock
    private StockTransactionRepository txRepo;

    @InjectMocks
    private StockService stockService;

    @Test
    void recordInIncreasesQuantityAndSavesTransaction() {
        Product product = buildProduct(1L, "SP001", 10, BigDecimal.valueOf(100_000));
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));

        stockService.record(TransactionType.IN, 1L, 5, BigDecimal.valueOf(95_000), "  Nhập bổ sung  ");

        assertEquals(15, product.getQuantity());
        verify(productRepo).save(product);

        ArgumentCaptor<StockTransaction> txCaptor = ArgumentCaptor.forClass(StockTransaction.class);
        verify(txRepo).save(txCaptor.capture());
        StockTransaction savedTx = txCaptor.getValue();
        assertEquals(TransactionType.IN, savedTx.getType());
        assertEquals(5, savedTx.getQuantity());
        assertEquals(BigDecimal.valueOf(95_000), savedTx.getUnitPrice());
        assertEquals("Nhập bổ sung", savedTx.getNote());
        assertNotNull(savedTx.getCreatedAt());
    }

    @Test
    void recordOutDecreasesQuantityWhenStockIsSufficient() {
        Product product = buildProduct(2L, "SP002", 10, BigDecimal.valueOf(50_000));
        when(productRepo.findById(2L)).thenReturn(Optional.of(product));

        stockService.record(TransactionType.OUT, 2L, 4, null, null);

        assertEquals(6, product.getQuantity());
        verify(productRepo).save(product);

        ArgumentCaptor<StockTransaction> txCaptor = ArgumentCaptor.forClass(StockTransaction.class);
        verify(txRepo).save(txCaptor.capture());
        assertEquals(BigDecimal.valueOf(50_000), txCaptor.getValue().getUnitPrice());
    }

    @Test
    void recordOutThrowsWhenStockIsInsufficient() {
        Product product = buildProduct(3L, "SP003", 3, BigDecimal.valueOf(50_000));
        when(productRepo.findById(3L)).thenReturn(Optional.of(product));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> stockService.record(TransactionType.OUT, 3L, 5, null, "Xuất quá tồn"));

        assertTrue(ex.getMessage().contains("Không đủ tồn kho"));
        assertEquals(3, product.getQuantity());
        verify(productRepo, never()).save(any());
        verify(txRepo, never()).save(any());
    }

    @Test
    void recordThrowsWhenQuantityIsNotPositive() {
        assertThrows(IllegalArgumentException.class,
                () -> stockService.record(TransactionType.IN, 1L, 0, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> stockService.record(TransactionType.OUT, 1L, -2, null, null));
        verifyNoInteractions(productRepo, txRepo);
    }

    @Test
    void recordThrowsWhenProductNotFound() {
        when(productRepo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> stockService.record(TransactionType.IN, 99L, 1, null, null));
        verify(txRepo, never()).save(any());
    }

    private Product buildProduct(Long id, String code, int quantity, BigDecimal price) {
        Product product = new Product();
        product.setId(id);
        product.setCode(code);
        product.setName("Sản phẩm " + code);
        product.setUnit("Cái");
        product.setQuantity(quantity);
        product.setMinStock(5);
        product.setPrice(price);
        return product;
    }
}

