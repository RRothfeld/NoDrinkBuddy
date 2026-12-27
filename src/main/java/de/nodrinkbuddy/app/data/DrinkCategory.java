package de.nodrinkbuddy.app.data;

public enum DrinkCategory {
    BEER("Bier", 5.0),
    WINE("Wein", 12.0),
    SPIRITS("Spirituosen", 40.0);

    public static final int[] QUICK_AMOUNTS_ML = new int[]{10, 50, 200, 500};

    private final String displayName;
    private final double defaultAbvPercent;

    DrinkCategory(String displayName, double defaultAbvPercent) {
        this.displayName = displayName;
        this.defaultAbvPercent = defaultAbvPercent;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getDefaultAbvPercent() {
        return defaultAbvPercent;
    }

    public static DrinkCategory fromNameOrDefault(String raw) {
        if (raw == null) return BEER;
        for (DrinkCategory c : values()) {
            if (c.name().equals(raw)) {
                return c;
            }
        }
        return BEER;
    }

    /**
     * Standard German guideline formula (BZgA/DHS):
     * Pure alcohol (g) = volume (ml) * (ABV % / 100) * 0.8 (density of ethanol).
     */
    public static double calculatePureAlcoholGrams(int volumeMl, double abvPercent) {
        if (volumeMl <= 0 || abvPercent <= 0.0) {
            return 0.0;
        }
        return volumeMl * (abvPercent / 100.0) * 0.8;
    }

    public static double roundToOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
