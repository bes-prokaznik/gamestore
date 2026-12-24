package ru.gamestore.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.gamestore.model.enums.Category;
import ru.gamestore.model.enums.Platform;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Товар магазина: консоль, игра или карта оплаты.
 * Платформа и категория — это строки каталога (заголовок и столбцы).
 */
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    /** Sony PlayStation / Microsoft Xbox / Nintendo — заголовок каталога. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Platform platform;

    /** Консоли / Игры / Карты оплаты — столбец каталога. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    private BigDecimal price = BigDecimal.ZERO;

    @Lob
    @Column(length = 4000)
    private String description;

    /** Возрастной рейтинг: 0+, 6+, 12+, 16+, 18+. */
    private String ageRating;

    /** Жанр (для игр), для консолей и карт — прочерк. */
    private String genre;

    /** Язык интерфейса. */
    private String language;

    /** Наличие в магазине, штук. */
    private int stock;

    /** Бонусы за покупку, в процентах от цены. */
    private int bonusPercent = 5;

    /** Список фотографий через запятую: ps5-1.svg,ps5-2.svg */
    @Column(length = 2000)
    private String photos;

    /** Акции, в которых участвует товар. */
    @ManyToMany
    @JoinTable(name = "product_promotion",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "promotion_id"))
    private List<Promotion> promotions = new ArrayList<>();

    private boolean active = true;

    /** Лучший действующий процент скидки среди акций товара. */
    @Transient
    private int bestDiscount = 0;

    /** Средний рейтинг по отзывам (заполняется сервисом). */
    @Transient
    private double avgRating;

    /** Количество отзывов о товаре (заполняется сервисом). */
    @Transient
    private long reviewCount;

    /** Цена со скидкой, если товар участвует в акции. */
    @Transient
    private BigDecimal discountedPrice;

    public boolean inStock() {
        return stock > 0;
    }

    public BigDecimal getDiscountedPrice() {
        return discountedPrice != null ? discountedPrice : price;
    }

    public String getPlatformTitle() {
        return platform.getDisplayName();
    }

    public String getCategoryTitle() {
        return category.getDisplayName();
    }
}
