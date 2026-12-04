package com.newhorizon.game.data;

import android.content.SharedPreferences;

/** The player's name, level and wallet. Saved on the device. */
public class PlayerProfile {
    private final SharedPreferences prefs;
    private String name;
    private int level;
    private int xp;
    private long cash;
    private long gold;

    public PlayerProfile(SharedPreferences prefs) {
        this.prefs = prefs;
        name = prefs.getString("name", "Edwin");
        level = prefs.getInt("level", 24);
        xp = prefs.getInt("xp", 7200);
        cash = prefs.getLong("cash", 124_500L);
        gold = prefs.getLong("gold", 350L);
    }

    public void save() {
        prefs.edit()
                .putString("name", name)
                .putInt("level", level)
                .putInt("xp", xp)
                .putLong("cash", cash)
                .putLong("gold", gold)
                .apply();
    }

    public String getName() {
        return name;
    }

    public void setName(String value) {
        if (value != null && !value.trim().isEmpty()) {
            name = value.trim().length() > 16 ? value.trim().substring(0, 16) : value.trim();
            save();
        }
    }

    public int getLevel() {
        return level;
    }

    /** XP needed to go from this level to the next. */
    public int xpForNextLevel() {
        return 10_000;
    }

    public float getXpProgress() {
        return Math.min(1f, xp / (float) xpForNextLevel());
    }

    public void addXp(int amount) {
        xp += amount;
        while (xp >= xpForNextLevel()) {
            xp -= xpForNextLevel();
            level++;
        }
        save();
    }

    public long getCash() {
        return cash;
    }

    public long getGold() {
        return gold;
    }

    public boolean spendCash(long amount) {
        if (amount < 0 || amount > cash) {
            return false;
        }
        cash -= amount;
        save();
        return true;
    }

    public void addCash(long amount) {
        cash += amount;
        save();
    }

    public void addGold(long amount) {
        gold += amount;
        save();
    }

    public boolean spendGold(long amount) {
        if (amount < 0 || amount > gold) {
            return false;
        }
        gold -= amount;
        save();
        return true;
    }
}
