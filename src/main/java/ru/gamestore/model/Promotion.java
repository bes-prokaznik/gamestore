package ru.gamestore.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Акция: «Новый год», «Хэллоуин» и любые другие.
 * Показывается рекламным баннером в шапке сайта.
 */
@Entity
@Table(name = "promotions")
@Getter
@Setter
@NoArgsConstructor
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 500)
    private String description;

    /** Скидка в процентах на товары акции. */
    private int discountPercent;

    /** Картинка баннера из /img/banners/. */
    private String bannerImage;

    private LocalDate validFrom;
    private LocalDate validUntil;

    /** Включена ли акция прямо сейчас. */
    private boolean active = false;

    @ManyToMany(mappedBy = "promotions")
    private List<Product> products = new ArrayList<>();
}
