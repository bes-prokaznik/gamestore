package ru.gamestore.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Форма товара для CRUD-операций в админ-панели.
 */
@Getter
@Setter
public class ProductForm {

    private Long id;

    @NotBlank(message = "Укажите название товара")
    @Size(max = 120, message = "Название не длиннее 120 символов")
    private String name;

    @NotBlank(message = "Выберите платформу")
    private String platform;

    @NotBlank(message = "Выберите категорию")
    private String category;

    @NotNull(message = "Укажите цену")
    @DecimalMin(value = "0.0", inclusive = false, message = "Цена должна быть больше нуля")
    private BigDecimal price;

    @Size(max = 4000, message = "Описание не длиннее 4000 символов")
    private String description;

    @Pattern(regexp = "^$|^[0-9+]{1,3}$|^[0-9]{1,2}\\+$", message = "Рейтинг в формате 0+, 6+, 12+, 16+, 18+")
    private String ageRating;

    private String genre;
    private String language;

    @Min(value = 0, message = "Наличие не может быть отрицательным")
    private int stock;

    @Min(0) @Max(100)
    private int bonusPercent;

    private String photos;

    private boolean active = true;
}
