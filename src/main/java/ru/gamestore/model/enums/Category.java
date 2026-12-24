package ru.gamestore.model.enums;

/**
 * Категории товаров внутри каждой платформы.
 */
public enum Category {
    CONSOLE("Консоли"),
    GAME("Игры"),
    PAYCARD("Карты оплаты");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
