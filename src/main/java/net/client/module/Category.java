package net.client.module;

public enum Category {
    HUD("HUD"),
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    VISUALS("Visuals");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return this.displayName;
    }
}
