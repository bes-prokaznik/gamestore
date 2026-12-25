package ru.gamestore.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.gamestore.dto.ProductForm;
import ru.gamestore.model.Product;
import ru.gamestore.model.Promotion;
import ru.gamestore.model.enums.Category;
import ru.gamestore.model.enums.Platform;
import ru.gamestore.service.PromotionService;
import ru.gamestore.service.ReviewService;
import ru.gamestore.service.ProductService;

import java.util.List;

/**
 * Админ-панель: CRUD-операции над товарами и акциями.
 * Доступ только у роли ADMIN.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ProductService productService;
    private final PromotionService promotionService;
    private final ReviewService reviewService;

    // ==================== Товары ====================

    @GetMapping("/products")
    public String list(Model model, @RequestParam(required = false) String search) {
        List<Product> products = productService.searchByName(search);
        model.addAttribute("products", products);
        model.addAttribute("search", search);
        return "admin/products";
    }

    @GetMapping("/products/new")
    public String createForm(Model model) {
        model.addAttribute("productForm", new ProductForm());
        return "admin/product-form";
    }

    @GetMapping("/products/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Product p = productService.getById(id);
        ProductForm form = new ProductForm();
        form.setId(p.getId());
        form.setName(p.getName());
        form.setPlatform(p.getPlatform().name());
        form.setCategory(p.getCategory().name());
        form.setPrice(p.getPrice());
        form.setDescription(p.getDescription());
        form.setAgeRating(p.getAgeRating());
        form.setGenre(p.getGenre());
        form.setLanguage(p.getLanguage());
        form.setStock(p.getStock());
        form.setBonusPercent(p.getBonusPercent());
        form.setPhotos(p.getPhotos());
        form.setActive(p.isActive());
        model.addAttribute("productForm", form);
        return "admin/product-form";
    }

    @PostMapping("/products")
    public String save(@Valid @ModelAttribute("productForm") ProductForm form,
                       BindingResult result) {
        if (result.hasErrors()) {
            return "admin/product-form";
        }
        if (form.getId() == null) {
            productService.create(form);
        } else {
            productService.update(form);
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/delete")
    public String delete(@PathVariable Long id) {
        productService.delete(id);
        return "redirect:/admin/products";
    }

    // ==================== Акции ====================

    @GetMapping("/promotions")
    public String promotions(Model model) {
        model.addAttribute("promotions", promotionService.getAll());
        model.addAttribute("products", productService.findAll());
        return "admin/promotions";
    }

    @PostMapping("/promotions/save")
    public String savePromotion(@RequestParam(required = false) Long id,
                                @RequestParam String title,
                                @RequestParam int discountPercent,
                                @RequestParam(defaultValue = "false") boolean active,
                                @RequestParam(required = false) List<Long> productIds) {
        Promotion promotion = id == null ? new Promotion() : promotionService.getById(id);
        promotion.setTitle(title);
        promotion.setDiscountPercent(discountPercent);
        promotion.setActive(active);
        promotionService.save(promotion, productIds); // ← новый сигнатура
        return "redirect:/admin/promotions";
    }
    @PostMapping("/promotions/{id}/delete")
    public String deletePromotion(@PathVariable Long id) {
        promotionService.delete(id);
        return "redirect:/admin/promotions";
    }
}
