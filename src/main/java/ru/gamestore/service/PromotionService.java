package ru.gamestore.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gamestore.model.Product;
import ru.gamestore.model.Promotion;
import ru.gamestore.repository.ProductRepository;
import ru.gamestore.repository.PromotionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PromotionService {

    private final PromotionRepository promotionRepository;
    private final ProductRepository productRepository; // ← новая зависимость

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

    /** Сохранение акции с привязкой выбранных товаров. */
    @Transactional
    public Promotion save(Promotion promotion, List<Long> productIds) {
        Promotion saved = promotionRepository.save(promotion);
        if (productIds != null) {
            for (Long productId : productIds) {
                Product product = productRepository.findById(productId)
                        .orElseThrow(() -> new IllegalArgumentException("Товар не найден"));
                if (!product.getPromotions().contains(saved)) {
                    product.getPromotions().add(saved);
                }
                productRepository.save(product);
            }
        }
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        Promotion promo = promotionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Акция не найдена"));
        for (Product product : promo.getProducts()) {
            product.getPromotions().remove(promo);
        }
        promo.getProducts().clear();
        promotionRepository.delete(promo);
    }
}