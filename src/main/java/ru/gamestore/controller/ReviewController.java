package ru.gamestore.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.gamestore.dto.ReviewForm;
import ru.gamestore.model.Product;
import ru.gamestore.model.User;
import ru.gamestore.service.ProductService;
import ru.gamestore.service.ReviewService;
import ru.gamestore.service.UserService;

import java.util.List;

/**
 * Оценка игр: найти игру по названию и поставить оценку 1–5 звёзд.
 */
@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ProductService productService;
    private final ReviewService reviewService;
    private final UserService userService;

    /** Страница «Оценить игру»: поиск по названию. */
    @GetMapping
    public String reviewsPage(Model model,
                              @RequestParam(required = false) String search) {
        List<Product> products = productService.searchByName(search);
        products.forEach(p -> p.setAvgRating(reviewService.averageRating(p)));
        model.addAttribute("products", products);
        model.addAttribute("search", search);
        return "reviews";
    }

    /** Сохранение оценки и отзыва. */
    @PostMapping("/new/{productId}")
    public String rate(@PathVariable Long productId,
                       @Valid @ModelAttribute("reviewForm") ReviewForm form,
                       BindingResult result,
                       Authentication auth, Model model) {
        if (result.hasErrors()) {
            return "redirect:/product/" + productId + "?ratingError";
        }
        User user = userService.getByEmail(auth.getName());
        reviewService.rate(user, productId, form);
        return "redirect:/product/" + productId + "#reviews";
    }
}
