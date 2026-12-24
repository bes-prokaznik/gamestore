package ru.gamestore.model.enums;

/**
 * Игровые платформы (производители консолей).
 */
public enum Platform {
    PLAYSTATION("Sony PlayStation"),
    XBOX("Microsoft Xbox"),
    NINTENDO("Nintendo");

    private final String displayName;

    Platform(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
