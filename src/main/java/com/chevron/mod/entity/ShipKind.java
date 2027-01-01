package com.chevron.mod.entity;

/**
 * The three ship classes that can be built from ship hull blocks and a ship core.
 * boxWidth / boxHeight / boxLength describe the build area around the core.
 */
public enum ShipKind {
    DEATH_GLIDER("death_glider", "Death Glider", 2.4F, 1.3F, 3, 2, 5, 10, 0.58F, 7.0F, 0.55F, 0.35F, "death_glider"),
    ALKESH("al_kesh", "Al'kesh", 4.2F, 2.2F, 5, 4, 7, 24, 0.34F, 4.0F, 0.60F, 0.90F, "al_kesh"),
    HAATAK("ha_tak", "Ha'tak", 6.0F, 3.6F, 7, 6, 9, 48, 0.20F, 2.8F, 0.55F, 1.30F, "ha_tak"),
    PUDDLE_JUMPER("puddle_jumper", "Puddle Jumper", 2.2F, 1.4F, 3, 2, 5, 12, 0.62F, 8.0F, 0.55F, 0.35F, "puddle_jumper"),
    WRAITH_DART("wraith_dart", "Wraith Dart", 2.0F, 1.1F, 3, 2, 5, 10, 0.70F, 8.5F, 0.60F, 0.30F, "wraith_dart"),
    HIVE_SHIP("hive_ship", "Hive Ship", 6.4F, 3.8F, 7, 6, 9, 56, 0.16F, 2.2F, 0.45F, 1.40F, "hive_ship"),
    DAEDALUS("daedalus", "Daedalus-class", 5.4F, 2.6F, 7, 5, 9, 44, 0.26F, 4.0F, 0.50F, 1.00F, "daedalus");

    private final String id;
    private final String displayName;
    private final float width;
    private final float height;
    private final int boxWidth;
    private final int boxHeight;
    private final int boxLength;
    private final int minHull;
    private final float speed;
    private final float turnSpeed;
    private final float verticalSpeed;
    private final float riderOffset;
    private final String texture;

    ShipKind(String id, String displayName, float width, float height, int boxWidth, int boxHeight, int boxLength,
             int minHull, float speed, float turnSpeed, float verticalSpeed, float riderOffset, String texture) {
        this.id = id;
        this.displayName = displayName;
        this.width = width;
        this.height = height;
        this.boxWidth = boxWidth;
        this.boxHeight = boxHeight;
        this.boxLength = boxLength;
        this.minHull = minHull;
        this.speed = speed;
        this.turnSpeed = turnSpeed;
        this.verticalSpeed = verticalSpeed;
        this.riderOffset = riderOffset;
        this.texture = texture;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    /** Damage of one ship weapon shot. */
    public float weaponDamage() {
        return switch (this) {
            case DEATH_GLIDER, PUDDLE_JUMPER -> 6.0F;
            case WRAITH_DART -> 7.0F;
            case ALKESH -> 8.0F;
            case HAATAK, DAEDALUS -> 12.0F;
            case HIVE_SHIP -> 14.0F;
        };
    }

    /** Number of player seats (pilot plus passengers). */
    public int passengerSeats() {
        return switch (this) {
            case DEATH_GLIDER, PUDDLE_JUMPER, WRAITH_DART -> 1;
            case ALKESH -> 2;
            case HAATAK, HIVE_SHIP, DAEDALUS -> 4;
        };
    }

    /** Hull health multiplier by ship size. */
    public float hullScale() {
        return switch (this) {
            case DEATH_GLIDER, PUDDLE_JUMPER, WRAITH_DART -> 0.6F;
            case ALKESH -> 1.4F;
            case HAATAK, DAEDALUS -> 2.4F;
            case HIVE_SHIP -> 3.0F;
        };
    }

    public float width() {
        return width;
    }

    public float height() {
        return height;
    }

    public int boxWidth() {
        return boxWidth;
    }

    public int boxHeight() {
        return boxHeight;
    }

    public int boxLength() {
        return boxLength;
    }

    public int minHull() {
        return minHull;
    }

    public float speed() {
        return speed;
    }

    public float turnSpeed() {
        return turnSpeed;
    }

    public float verticalSpeed() {
        return verticalSpeed;
    }

    public float riderOffset() {
        return riderOffset;
    }

    public String texture() {
        return texture;
    }

    public static ShipKind byId(String id) {
        for (ShipKind kind : values()) {
            if (kind.id.equals(id)) {
                return kind;
            }
        }
        return DEATH_GLIDER;
    }
}
