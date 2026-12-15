package com.example.warehouse.service;

import com.example.warehouse.model.Product;
import com.example.warehouse.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repo;

    @InjectMocks
    private ProductService productService;

    @Test
    void searchWithBlankKeywordReturnsAllSortedByName() {
        when(repo.findAll(Sort.by("name"))).thenReturn(List.of());

        productService.search("   ");

        verify(repo).findAll(Sort.by("name"));
    }

    @Test
    void searchWithKeywordTrimsAndQueriesByNameOrCode() {
        when(repo.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase("sp001", "sp001"))
                .thenReturn(List.of());

        productService.search("  sp001 ");

        verify(repo).findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase("sp001", "sp001");
    }

    @Test
    void totalQuantityAndValueComputeCorrectly() {
        Product p1 = new Product();
        p1.setQuantity(10);
        p1.setMinStock(5);
        p1.setPrice(BigDecimal.valueOf(20_000));

        Product p2 = new Product();
        p2.setQuantity(5);
        p2.setMinStock(5);
        p2.setPrice(BigDecimal.valueOf(10_000));

        when(repo.findAll()).thenReturn(List.of(p1, p2));

        assertEquals(15, productService.totalQuantity());
        assertEquals(BigDecimal.valueOf(250_000), productService.totalValue());
        assertFalse(p1.isLowStock());
        assertTrue(p2.isLowStock());
    }
}

