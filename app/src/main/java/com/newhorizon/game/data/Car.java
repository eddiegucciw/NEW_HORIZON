package com.newhorizon.game.data;

import java.util.Arrays;
import java.util.Locale;

/** One car in the garage: its performance parts, look and tuning. */
public class Car {
    public final String id;
    public final String name;
    public final String category;
    public final int thumbnail; // drawable resource
    private final int basePower;
    private final float baseTopSpeed; // km/h
    private final float baseAccel;    // seconds 0-100 km/h
    private final float baseHandling; // 0..1

    public final int[] upgrades = new int[Catalog.UPGRADES.length];
    public int paint;
    public int livery;
    public int bodyKit;
    public int wheels;
    public int tint;
    public String plate;
    public final float[] tuning = new float[Catalog.TUNING.length];

    public Car(String id, String name, String category, int thumbnail, int basePower, float baseTopSpeed,
               float baseAccel, float baseHandling, int paint, String plate) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.thumbnail = thumbnail;
        this.basePower = basePower;
        this.baseTopSpeed = baseTopSpeed;
        this.baseAccel = baseAccel;
        this.baseHandling = baseHandling;
        this.paint = paint;
        this.plate = plate;
        Arrays.fill(tuning, 0.5f);
    }

    public Car copy() {
        Car c = new Car(id, name, category, thumbnail, basePower, baseTopSpeed, baseAccel, baseHandling,
                paint, plate);
        c.copyFrom(this);
        return c;
    }

    public void copyFrom(Car o) {
        System.arraycopy(o.upgrades, 0, upgrades, 0, upgrades.length);
        System.arraycopy(o.tuning, 0, tuning, 0, tuning.length);
        paint = o.paint;
        livery = o.livery;
        bodyKit = o.bodyKit;
        wheels = o.wheels;
        tint = o.tint;
        plate = o.plate;
    }

    public int power() {
        return basePower + upgrades[0] * 45 + upgrades[1] * 60;
    }

    public int topSpeed() {
        float aero = bodyKit * 2f - tuning[3] * 12f;
        return Math.round(baseTopSpeed + upgrades[0] * 6 + upgrades[1] * 5 + upgrades[2] * 4 + aero
                + (tuning[4] - 0.5f) * 16f);
    }

    public float accel() {
        float t = baseAccel - (upgrades[0] + upgrades[1]) * 0.07f - upgrades[2] * 0.05f
                - upgrades[3] * 0.03f - upgrades[6] * 0.04f - (0.5f - tuning[4]) * 0.2f;
        return Math.max(1.6f, t);
    }

    public float handling() {
        float h = baseHandling + upgrades[3] * 0.025f + upgrades[4] * 0.015f + upgrades[5] * 0.03f
                + upgrades[6] * 0.015f + bodyKit * 0.02f + tuning[3] * 0.04f;
        return Math.min(1f, h);
    }

    public String accelText() {
        return String.format(Locale.US, "%.1f s", accel());
    }

    /** Overall class used by races: D, C, B, A, S, X. */
    public String performanceClass() {
        int score = Math.round(power() / 10f + topSpeed() / 4f + (5f - accel()) * 40 + handling() * 200);
        String[] classes = {"D", "C", "B", "A", "S", "X"};
        int i = Math.max(0, Math.min(classes.length - 1, (score - 280) / 40));
        return classes[i];
    }

    /** Looks score: how much of the car has been customised. */
    public String visualRating() {
        int score = (paint != 0 ? 2 : 0) + livery * 2 + bodyKit * 2 + wheels + (tint > 0 ? 1 : 0)
                + (plate != null && !plate.startsWith("NH") ? 1 : 0);
        if (score >= 14) return "S";
        if (score >= 6) return "A";
        if (score >= 3) return "B";
        return "C";
    }

    /** Cost of turning base into this configuration (only additions are charged). */
    public long costFrom(Car base) {
        long total = 0;
        for (int i = 0; i < upgrades.length; i++) {
            for (int lvl = base.upgrades[i]; lvl < upgrades[i]; lvl++) {
                total += Catalog.upgradePrice(i, lvl);
            }
        }
        if (paint != base.paint) total += Catalog.PAINTS[paint].price;
        if (livery != base.livery) total += Catalog.LIVERY_PRICES[livery];
        if (bodyKit != base.bodyKit) total += Catalog.BODY_KIT_PRICES[bodyKit];
        if (wheels != base.wheels) total += Catalog.WHEEL_PRICES[wheels];
        if (tint != base.tint) total += Catalog.TINT_PRICES[tint];
        if (plate != null && !plate.equals(base.plate)) total += Catalog.PLATE_PRICE;
        return total;
    }

    public boolean sameAs(Car o) {
        return Arrays.equals(upgrades, o.upgrades) && Arrays.equals(tuning, o.tuning) && paint == o.paint
                && livery == o.livery && bodyKit == o.bodyKit && wheels == o.wheels && tint == o.tint
                && (plate == null ? o.plate == null : plate.equals(o.plate));
    }

    String serialize() {
        StringBuilder b = new StringBuilder();
        for (int u : upgrades) b.append(u).append(',');
        b.append(paint).append(',').append(livery).append(',').append(bodyKit).append(',')
                .append(wheels).append(',').append(tint).append(',');
        for (float t : tuning) b.append(t).append(',');
        return b.toString();
    }

    void deserialize(String data, String savedPlate) {
        if (data == null) return;
        try {
            String[] p = data.split(",");
            int i = 0;
            for (int k = 0; k < upgrades.length; k++) upgrades[k] = Integer.parseInt(p[i++]);
            paint = Integer.parseInt(p[i++]);
            livery = Integer.parseInt(p[i++]);
            bodyKit = Integer.parseInt(p[i++]);
            wheels = Integer.parseInt(p[i++]);
            tint = Integer.parseInt(p[i++]);
            for (int k = 0; k < tuning.length; k++) tuning[k] = Float.parseFloat(p[i++]);
        } catch (RuntimeException ignored) {
            // Older or damaged save: keep the defaults for whatever could not be read.
        }
        if (savedPlate != null) plate = savedPlate;
    }
}
