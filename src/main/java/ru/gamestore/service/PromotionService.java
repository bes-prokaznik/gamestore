package ru.gamestore.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.gamestore.model.Promotion;
import ru.gamestore.repository.PromotionRepository;

import java.util.List;

/**
 * Акции: «Новый год», «Хэллоуин» и другие. Управление — в админ-панели.
 */
@Service
@RequiredArgsConstructor
public class PromotionService {

    private final PromotionRepository promotionRepository;

    /** Активные акции для рекламного баннера в шапке сайта. */
    public List<Promotion> getActivePromotions() {
        return promotionRepository.findByActiveTrue();
    }

    public List<Promotion> getAll() {
        return promotionRepository.findAllByOrderByValidFromDesc();
    }

    public Promotion getById(Long id) {
        return promotionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Акция не найдена"));
    }

    public Promotion save(Promotion promotion) {
        return promotionRepository.save(promotion);
    }

    public void delete(Long id) {
        promotionRepository.deleteById(id);
    }
}
