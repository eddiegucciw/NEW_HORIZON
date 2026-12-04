package com.newhorizon.game.data;

/** Names, colours and prices of everything the garage sells. */
public final class Catalog {
    private Catalog() {}

    public static final class Paint {
        public final String name;
        public final int color;
        public final long price;

        Paint(String name, int color, long price) {
            this.name = name;
            this.color = color;
            this.price = price;
        }
    }

    public static final Paint[] PAINTS = {
            new Paint("HORIZON CYAN", 0xFF1FA8D8, 0),
            new Paint("MIDNIGHT TITANIUM", 0xFF5A6068, 4_000),
            new Paint("SUNSET ORANGE", 0xFFE8731C, 4_000),
            new Paint("ARCTIC WHITE", 0xFFE6EAEE, 4_000),
            new Paint("RACING RED", 0xFFD01E28, 4_000),
            new Paint("EMERALD GREEN", 0xFF15A05A, 4_000),
            new Paint("ROYAL PURPLE", 0xFF7438C8, 6_000),
            new Paint("SOLAR YELLOW", 0xFFF0C820, 6_000),
            new Paint("CARBON BLACK", 0xFF1C1E22, 6_000),
    };

    public static final String[] LIVERIES = {"NONE", "RACING STRIPES", "HORIZON SPLASH", "CARBON HOOD",
            "NEON CIRCUIT"};
    public static final long[] LIVERY_PRICES = {0, 3_000, 6_500, 5_000, 9_000};

    public static final String[] BODY_KITS = {"STOCK", "STREET", "AERO", "TRACK WIDEBODY"};
    public static final long[] BODY_KIT_PRICES = {0, 8_000, 15_000, 28_000};

    public static final String[] WHEELS = {"STOCK FORGED", "TURBINE", "MESH", "SPLIT SPOKE", "MONOBLOCK"};
    public static final long[] WHEEL_PRICES = {0, 5_000, 4_500, 6_000, 9_500};

    public static final String[] TINTS = {"NONE", "LIGHT 20%", "MEDIUM 35%", "DARK 50%", "LIMO 70%"};
    public static final long[] TINT_PRICES = {0, 800, 1_200, 1_600, 2_000};

    public static final long PLATE_PRICE = 1_500;

    public static final String[] UPGRADES = {"ENGINE", "TURBO", "TRANSMISSION", "TIRES", "BRAKES",
            "SUSPENSION", "WEIGHT REDUCTION"};
    public static final long[] UPGRADE_BASE_PRICES = {9_000, 11_000, 7_000, 5_000, 4_500, 6_000, 8_000};
    public static final int MAX_UPGRADE = 5;

    public static final String[] TUNING = {"RIDE HEIGHT", "SPRING STIFFNESS", "BRAKE BIAS", "DOWNFORCE",
            "GEAR RATIO", "TIRE PRESSURE"};
    public static final String[][] TUNING_ENDS = {{"LOW", "HIGH"}, {"SOFT", "STIFF"}, {"FRONT", "REAR"},
            {"LOW", "HIGH"}, {"ACCEL", "TOP SPEED"}, {"LOW", "HIGH"}};

    /** Price of taking upgrade part from level to level + 1. */
    public static long upgradePrice(int part, int level) {
        return UPGRADE_BASE_PRICES[part] * (level + 1);
    }
}
