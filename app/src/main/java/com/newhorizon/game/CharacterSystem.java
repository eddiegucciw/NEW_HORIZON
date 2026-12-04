package com.newhorizon.game;

import android.content.SharedPreferences;

/** Player character look. Saved on the device. */
public class CharacterSystem {
    public enum Gender { MALE, FEMALE }

    public static final String[] OUTFITS = {"HORIZON ELITE", "RACING SUIT", "STREET JACKET", "NIGHT RUNNER"};
    public static final String[] APPEARANCES = {"DEFAULT", "SHORT HAIR", "BEARD", "SHAVED", "LONG HAIR"};

    private final SharedPreferences prefs;
    private Gender gender;
    private int outfit;
    private int appearance;

    public CharacterSystem(SharedPreferences prefs) {
        this.prefs = prefs;
        gender = "FEMALE".equals(prefs.getString("gender", "MALE")) ? Gender.FEMALE : Gender.MALE;
        outfit = Math.abs(prefs.getInt("outfit", 0)) % OUTFITS.length;
        appearance = Math.abs(prefs.getInt("appearance", 0)) % APPEARANCES.length;
    }

    private void save() {
        prefs.edit().putString("gender", gender.name()).putInt("outfit", outfit)
                .putInt("appearance", appearance).apply();
    }

    public void selectGender(Gender value) {
        if (value != null) { gender = value; save(); }
    }

    public void nextOutfit() { outfit = (outfit + 1) % OUTFITS.length; save(); }
    public void nextAppearance() { appearance = (appearance + 1) % APPEARANCES.length; save(); }

    public Gender getGender() { return gender; }
    public String getOutfit() { return OUTFITS[outfit]; }
    public String getAppearance() { return APPEARANCES[appearance]; }
}
