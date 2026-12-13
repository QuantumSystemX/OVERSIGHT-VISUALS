package dev.oversight.visuals.module;

public enum Category {
    VISUALS("Visuals"),
    HUD("HUD"),
    ANIMATIONS("Animations"),
    RENDER("Render"),
    UTILITY("Utility"),
    COSMETIC("Cosmetic"),
    SERVER("Server");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
