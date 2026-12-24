package ru.gamestore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.gamestore.model.Product;
import ru.gamestore.model.Review;
import ru.gamestore.model.User;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByProductOrderByCreatedAtDesc(Product product);

    Optional<Review> findByUserAndProduct(User user, Product product);

    boolean existsByUserAndProduct(User user, Product product);

    @Query("select coalesce(avg(r.rating), 0) from Review r where r.product = :product")
    double averageRating(Product product);

    long countByProduct(Product product);
}
