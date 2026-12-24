package ru.gamestore.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ru.gamestore.dto.ReviewForm;
import ru.gamestore.model.Product;
import ru.gamestore.model.Review;
import ru.gamestore.model.User;
import ru.gamestore.service.*;

import java.util.List;

/**
 * Просмотр товара: фото (карусель), характеристики, отзывы,
 * добавить/удалить в корзину, оплатить.
 */
@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ReviewService reviewService;
    private final CartService cartService;
    private final UserService userService;
    private final WebUtils webUtils;

    @GetMapping("/product/{id}")
    public String productPage(@PathVariable Long id, Authentication auth, Model model) {
        Product product = productService.getById(id);
        List<String> photos = productService.photoList(product);

        model.addAttribute("product", product);
        model.addAttribute("photos", photos);
        model.addAttribute("bonus", productService.bonusFor(product));
        model.addAttribute("reviews", reviewService.getByProduct(product));
        model.addAttribute("reviewForm", new ReviewForm());

        User user = webUtils.currentUser(auth);
        if (user != null) {
            model.addAttribute("cartCount", cartService.getCount(user));
            model.addAttribute("inCart", cartService.getCart(user).stream()
                    .anyMatch(i -> i.getProduct().getId().equals(id)));
            List<Review> productReviews = reviewService.getByProduct(product);
            model.addAttribute("reviews", productReviews);
            model.addAttribute("myReview", productReviews.stream()
                    .anyMatch(r -> r.getUser().getId().equals(user.getId())));
            model.addAttribute("myRating", productReviews.stream()
                    .filter(r -> r.getUser().getId().equals(user.getId()))
                    .mapToInt(Review::getRating)
                    .findFirst()
                    .orElse(0));
        }
        return "product";
    }
}
