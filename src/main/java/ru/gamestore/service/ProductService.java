package ru.gamestore.service;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gamestore.dto.ProductForm;
import ru.gamestore.model.Product;
import ru.gamestore.model.Promotion;
import ru.gamestore.model.enums.Category;
import ru.gamestore.model.enums.Platform;
import ru.gamestore.repository.ProductRepository;
import ru.gamestore.repository.ReviewRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Каталог: фильтры по параметрам, сортировка, CRUD товаров.
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;

    /**
     * Поиск по каталогу с фильтрами:
     * платформа, категория, возрастной рейтинг, жанр, язык, наличие (штук),
     * сортировка: по алфавиту, по цене, по наличию.
     */
    @Transactional(readOnly = true)
    public Page<Product> search(Platform platform, Category category, String ageRating,
                                String genre, String language, Integer minStock,
                                String search, String sort, int page) {

        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("active")));
            if (platform != null) predicates.add(cb.equal(root.get("platform"), platform));
            if (category != null) predicates.add(cb.equal(root.get("category"), category));
            if (ageRating != null && !ageRating.isBlank())
                predicates.add(cb.equal(root.get("ageRating"), ageRating));
            if (genre != null && !genre.isBlank())
                predicates.add(cb.equal(cb.lower(root.get("genre")), genre.toLowerCase()));
            if (language != null && !language.isBlank())
                predicates.add(cb.equal(cb.lower(root.get("language")), language.toLowerCase()));
            if (minStock != null)
                predicates.add(cb.ge(root.get("stock"), minStock));
            if (search != null && !search.isBlank())
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + search.toLowerCase() + "%"));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sorting = switch (sort == null ? "name" : sort) {
            case "priceAsc" -> Sort.by("price").ascending();
            case "priceDesc" -> Sort.by("price").descending();
            case "stockDesc" -> Sort.by(Sort.Order.desc("stock"));
            case "nameDesc" -> Sort.by("name").descending();
            default -> Sort.by("name").ascending();
        };

        Pageable pageable = PageRequest.of(Math.max(0, page - 1), 10, sorting);
        Page<Product> result = productRepository.findAll(spec, pageable);
        result.forEach(this::fillTransient);
        return result;
    }

    /** Товары одной платформы и категории — для выпадающего меню каталога. */
    public List<Product> findByPlatformAndCategory(Platform platform, Category category) {
        List<Product> list = productRepository.findByActiveTrueAndPlatformAndCategoryOrderByName(platform, category);
        list.forEach(this::fillTransient);
        return list;
    }

    public List<Product> searchByName(String q) {
        List<Product> list = productRepository.searchByName(q == null ? "" : q);
        list.forEach(this::fillTransient);
        return list;
    }

    public Product getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Товар не найден"));
        fillTransient(product);
        return product;
    }

    /**
     * Заполняет вычисляемые поля: лучший действующий дисконт из акций,
     * цену со скидкой и средний рейтинг отзывов.
     */
    public void fillTransient(Product product) {
        int discount = 0;
        LocalDate today = LocalDate.now();
        for (Promotion p : product.getPromotions()) {
            boolean activeNow = p.isActive()
                    && (p.getValidFrom() == null || !p.getValidFrom().isAfter(today))
                    && (p.getValidUntil() == null || !p.getValidUntil().isBefore(today));
            if (activeNow) {
                discount = Math.max(discount, p.getDiscountPercent());
            }
        }
        product.setBestDiscount(discount);
        if (discount > 0) {
            BigDecimal factor = BigDecimal.valueOf(100 - discount).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            product.setDiscountedPrice(product.getPrice().multiply(factor).setScale(2, RoundingMode.HALF_UP));
        } else {
            product.setDiscountedPrice(product.getPrice());
        }
        product.setAvgRating(Math.round(reviewRepository.averageRating(product) * 10) / 10.0);
        product.setReviewCount(reviewRepository.countByProduct(product));
    }

    /** Сколько бонусов начислят за покупку товара. */
    public int bonusFor(Product product) {
        return (int) Math.round(product.getDiscountedPrice().doubleValue() * product.getBonusPercent() / 100);
    }

    public List<String> photoList(Product product) {
        if (product.getPhotos() == null || product.getPhotos().isBlank()) {
            return List.of("placeholder.svg");
        }
        return List.of(product.getPhotos().split("\\s*,\\s*"));
    }

    // ==================== CRUD (админ) ====================

    public List<Product> findAll() {
        List<Product> all = productRepository.findAll();
        all.forEach(this::fillTransient);
        return all;
    }

    @Transactional
    public Product create(ProductForm form) {
        Product product = new Product();
        applyForm(product, form);
        return productRepository.save(product);
    }

    @Transactional
    public Product update(ProductForm form) {
        Product product = getById(form.getId());
        applyForm(product, form);
        return productRepository.save(product);
    }

    @Transactional
    public void delete(Long id) {
        productRepository.deleteById(id);
    }

    private void applyForm(Product product, ProductForm form) {
        product.setName(form.getName());
        product.setPlatform(Platform.valueOf(form.getPlatform()));
        product.setCategory(Category.valueOf(form.getCategory()));
        product.setPrice(form.getPrice());
        product.setDescription(form.getDescription());
        product.setAgeRating(form.getAgeRating());
        product.setGenre(form.getGenre());
        product.setLanguage(form.getLanguage());
        product.setStock(form.getStock());
        product.setBonusPercent(form.getBonusPercent());
        product.setPhotos(form.getPhotos());
        product.setActive(form.isActive());
    }
}
