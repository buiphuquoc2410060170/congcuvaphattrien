package com.example.warehouse.controller;

import com.example.warehouse.model.Category;
import com.example.warehouse.repository.CategoryRepository;
import com.example.warehouse.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryController(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        return "categories/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("category", new Category());
        return "categories/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryRepository.findById(id).orElseThrow());
        return "categories/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("category") Category category, BindingResult result,
                       RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "categories/form";
        }
        categoryRepository.save(category);
        ra.addFlashAttribute("success", "Đã lưu danh mục " + category.getName());
        return "redirect:/categories";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        if (productRepository.countByCategoryId(id) > 0) {
            ra.addFlashAttribute("error", "Không thể xóa: còn sản phẩm thuộc danh mục này");
        } else {
            categoryRepository.deleteById(id);
            ra.addFlashAttribute("success", "Đã xóa danh mục");
        }
        return "redirect:/categories";
    }
}
