package ru.gamestore.model.enums;

/**
 * Статусы заказа.
 */
public enum OrderStatus {
    NEW("Оформлен"),
    PAID("Оплачен"),
    SHIPPED("Отправлен"),
    DELIVERED("Доставлен"),
    CANCELLED("Отменён");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
