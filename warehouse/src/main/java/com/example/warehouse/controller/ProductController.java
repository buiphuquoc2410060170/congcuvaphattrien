package com.example.warehouse.controller;

import com.example.warehouse.model.Product;
import com.example.warehouse.repository.CategoryRepository;
import com.example.warehouse.repository.ProductRepository;
import com.example.warehouse.repository.SupplierRepository;
import com.example.warehouse.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public ProductController(ProductService productService, ProductRepository productRepository,
                             CategoryRepository categoryRepository, SupplierRepository supplierRepository) {
        this.productService = productService;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("products", productService.search(q));
        model.addAttribute("q", q);
        return "products/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("product", new Product());
        loadLists(model, null, null);
        return "products/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Product p = productService.get(id);
        model.addAttribute("product", p);
        loadLists(model, p.getCategory() == null ? null : p.getCategory().getId(),
                p.getSupplier() == null ? null : p.getSupplier().getId());
        return "products/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("product") Product product, BindingResult result,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(required = false) Long supplierId,
                       Model model, RedirectAttributes ra) {

        // Mã sản phẩm không được trùng
        String code = product.getCode() == null ? "" : product.getCode().trim();
        productRepository.findByCode(code)
                .filter(d -> !d.getId().equals(product.getId()))
                .ifPresent(d -> result.rejectValue("code", "duplicate", "Mã sản phẩm đã tồn tại"));
        if (categoryId == null) {
            result.rejectValue("category", "required", "Vui lòng chọn danh mục");
        }
        if (result.hasErrors()) {
            loadLists(model, categoryId, supplierId);
            return "products/form";
        }

        product.setCode(code);
        product.setCategory(categoryRepository.findById(categoryId).orElseThrow());
        product.setSupplier(supplierId == null ? null : supplierRepository.findById(supplierId).orElse(null));
        // Khi sửa: số lượng tồn chỉ thay đổi qua phiếu nhập/xuất
        if (product.getId() != null) {
            product.setQuantity(productService.get(product.getId()).getQuantity());
        }
        productService.save(product);
        ra.addFlashAttribute("success", "Đã lưu sản phẩm " + product.getName());
        return "redirect:/products";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            productService.delete(id);
            ra.addFlashAttribute("success", "Đã xóa sản phẩm");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("error", "Không thể xóa: sản phẩm đã phát sinh phiếu nhập/xuất");
        }
        return "redirect:/products";
    }

    private void loadLists(Model model, Long categoryId, Long supplierId) {
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("suppliers", supplierRepository.findAll());
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("supplierId", supplierId);
    }
}
