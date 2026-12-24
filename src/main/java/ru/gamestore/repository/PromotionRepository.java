package ru.gamestore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.gamestore.model.Promotion;

import java.util.List;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {
    List<Promotion> findByActiveTrue();
    List<Promotion> findAllByOrderByValidFromDesc();
}
