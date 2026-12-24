package ru.gamestore.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gamestore.dto.ReviewForm;
import ru.gamestore.model.Product;
import ru.gamestore.model.Review;
import ru.gamestore.model.User;
import ru.gamestore.repository.ReviewRepository;

import java.util.List;

/**
 * Отзывы и оценки игр: 1–5 звёзд, один отзыв на товар от пользователя.
 */
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductService productService;

    public List<Review> getByProduct(Product product) {
        return reviewRepository.findByProductOrderByCreatedAtDesc(product);
    }

    /** Поставить оценку или обновить свою. */
    @Transactional
    public Review rate(User user, Long productId, ReviewForm form) {
        Product product = productService.getById(productId);
        Review review = reviewRepository.findByUserAndProduct(user, product).orElse(null);
        if (review == null) {
            review = new Review();
            review.setUser(user);
            review.setProduct(product);
        }
        review.setRating(form.getRating());
        review.setComment(form.getComment());
        return reviewRepository.save(review);
    }

    public double averageRating(Product product) {
        return reviewRepository.averageRating(product);
    }
}
