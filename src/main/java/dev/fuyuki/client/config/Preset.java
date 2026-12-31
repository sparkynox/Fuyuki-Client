package dev.fuyuki.client.config;

public enum Preset {
    VANILLA("Vanilla"),
    BALANCED("Balanced"),
    COMPETITIVE("Competitive"),
    POTATO("Pojav / Potato"),
    CUSTOM("Custom");

    public final String label;

    Preset(String label) {
        this.label = label;
    }

    public Preset nextStandard() {
        return switch (this) {
            case VANILLA -> BALANCED;
            case BALANCED -> COMPETITIVE;
            case COMPETITIVE -> POTATO;
            case POTATO, CUSTOM -> VANILLA;
        };
    }
}
