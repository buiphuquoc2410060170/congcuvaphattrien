package com.example.warehouse.controller;

import com.example.warehouse.model.TransactionType;
import com.example.warehouse.service.ProductService;
import com.example.warehouse.service.StockService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/stock")
public class StockController {

    private final StockService stockService;
    private final ProductService productService;

    public StockController(StockService stockService, ProductService productService) {
        this.stockService = stockService;
        this.productService = productService;
    }

    @GetMapping("/in")
    public String inForm(Model model) {
        return form(model, TransactionType.IN);
    }

    @GetMapping("/out")
    public String outForm(Model model) {
        return form(model, TransactionType.OUT);
    }

    @PostMapping("/in")
    public String in(@RequestParam Long productId, @RequestParam int quantity,
                     @RequestParam(required = false) BigDecimal unitPrice,
                     @RequestParam(required = false) String note,
                     Model model, RedirectAttributes ra) {
        return submit(TransactionType.IN, productId, quantity, unitPrice, note, model, ra);
    }

    @PostMapping("/out")
    public String out(@RequestParam Long productId, @RequestParam int quantity,
                      @RequestParam(required = false) BigDecimal unitPrice,
                      @RequestParam(required = false) String note,
                      Model model, RedirectAttributes ra) {
        return submit(TransactionType.OUT, productId, quantity, unitPrice, note, model, ra);
    }

    @GetMapping("/history")
    public String history(@RequestParam(required = false) TransactionType type, Model model) {
        model.addAttribute("transactions", stockService.history(type));
        model.addAttribute("filter", type);
        return "stock/history";
    }

    private String submit(TransactionType type, Long productId, int quantity, BigDecimal unitPrice,
                          String note, Model model, RedirectAttributes ra) {
        try {
            stockService.record(type, productId, quantity, unitPrice, note);
            ra.addFlashAttribute("success", "Đã ghi nhận " + type.getLabel().toLowerCase());
            return "redirect:/stock/history";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return form(model, type);
        }
    }

    private String form(Model model, TransactionType type) {
        model.addAttribute("type", type);
        model.addAttribute("products", productService.search(null));
        return "stock/form";
    }
}
