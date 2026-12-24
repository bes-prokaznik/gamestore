package ru.gamestore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.gamestore.model.Order;
import ru.gamestore.model.User;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByCreatedAtDesc(User user);
}
