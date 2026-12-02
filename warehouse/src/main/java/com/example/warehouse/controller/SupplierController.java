package com.example.warehouse.controller;

import com.example.warehouse.model.Supplier;
import com.example.warehouse.repository.ProductRepository;
import com.example.warehouse.repository.SupplierRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/suppliers")
public class SupplierController {

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public SupplierController(SupplierRepository supplierRepository, ProductRepository productRepository) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("suppliers", supplierRepository.findAll());
        return "suppliers/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("supplier", new Supplier());
        return "suppliers/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("supplier", supplierRepository.findById(id).orElseThrow());
        return "suppliers/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("supplier") Supplier supplier, BindingResult result,
                       RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "suppliers/form";
        }
        supplierRepository.save(supplier);
        ra.addFlashAttribute("success", "Đã lưu nhà cung cấp " + supplier.getName());
        return "redirect:/suppliers";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        if (productRepository.countBySupplierId(id) > 0) {
            ra.addFlashAttribute("error", "Không thể xóa: còn sản phẩm của nhà cung cấp này");
        } else {
            supplierRepository.deleteById(id);
            ra.addFlashAttribute("success", "Đã xóa nhà cung cấp");
        }
        return "redirect:/suppliers";
    }
}
