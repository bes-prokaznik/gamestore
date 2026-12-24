package ru.gamestore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.gamestore.model.CartItem;
import ru.gamestore.model.Product;
import ru.gamestore.model.User;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);
    Optional<CartItem> findByUserAndProduct(User user, Product product);
    void deleteByUser(User user);
}
