package com.example.warehouse.controller;

import com.example.warehouse.repository.CategoryRepository;
import com.example.warehouse.repository.SupplierRepository;
import com.example.warehouse.service.ProductService;
import com.example.warehouse.service.StockService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HomeController {

    private final ProductService productService;
    private final StockService stockService;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public HomeController(ProductService productService, StockService stockService,
                          CategoryRepository categoryRepository, SupplierRepository supplierRepository) {
        this.productService = productService;
        this.stockService = stockService;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("productCount", productService.search(null).size());
        model.addAttribute("categoryCount", categoryRepository.count());
        model.addAttribute("supplierCount", supplierRepository.count());
        model.addAttribute("totalQuantity", productService.totalQuantity());
        model.addAttribute("totalValue", productService.totalValue());
        model.addAttribute("lowStock", productService.lowStock());
        model.addAttribute("recent", stockService.recent());
        return "index";
    }

    @GetMapping("/health")
    @ResponseBody
    public String health() {
        return "OK";
    }
}
