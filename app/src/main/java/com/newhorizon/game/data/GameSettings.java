package com.newhorizon.game.data;

import android.content.SharedPreferences;

/** Every option on the settings screen. Edit a {@link #copy()}, then {@link #applyFrom} to keep it. */
public class GameSettings {
    public static final String[] CONTROLS = {"Touch", "Tilt", "Gamepad"};
    public static final String[] RESOLUTIONS = {"Native", "2560x1440", "1920x1080", "1600x900", "1280x720"};
    public static final String[] QUALITY = {"LOW", "MEDIUM", "HIGH", "ULTRA"};

    public int controls;
    public float difficulty = 0.4f;
    public boolean abs, tcs, stm;

    public int resolution;
    public int quality = 2;
    public boolean hdr;
    public float fov = 0.5f;

    public float masterVolume = 0.8f;
    public float musicVolume = 0.65f;
    public float sfxVolume = 0.5f;
    public boolean engineAudio;

    public boolean rumble;
    public float deadzone = 0.5f;

    public boolean cloudSave;

    private SharedPreferences prefs;

    private GameSettings() {}

    public static GameSettings load(SharedPreferences prefs) {
        GameSettings s = new GameSettings();
        s.prefs = prefs;
        s.controls = prefs.getInt("controls", s.controls);
        s.difficulty = prefs.getFloat("difficulty", s.difficulty);
        s.abs = prefs.getBoolean("abs", s.abs);
        s.tcs = prefs.getBoolean("tcs", s.tcs);
        s.stm = prefs.getBoolean("stm", s.stm);
        s.resolution = prefs.getInt("resolution", s.resolution);
        s.quality = prefs.getInt("quality", s.quality);
        s.hdr = prefs.getBoolean("hdr", s.hdr);
        s.fov = prefs.getFloat("fov", s.fov);
        s.masterVolume = prefs.getFloat("masterVolume", s.masterVolume);
        s.musicVolume = prefs.getFloat("musicVolume", s.musicVolume);
        s.sfxVolume = prefs.getFloat("sfxVolume", s.sfxVolume);
        s.engineAudio = prefs.getBoolean("engineAudio", s.engineAudio);
        s.rumble = prefs.getBoolean("rumble", s.rumble);
        s.deadzone = prefs.getFloat("deadzone", s.deadzone);
        s.cloudSave = prefs.getBoolean("cloudSave", s.cloudSave);
        return s;
    }

    public GameSettings copy() {
        GameSettings s = new GameSettings();
        s.applyFrom(this);
        s.prefs = null;
        return s;
    }

    /** Takes every value from other and saves if this is the stored instance. */
    public void applyFrom(GameSettings o) {
        controls = o.controls;
        difficulty = o.difficulty;
        abs = o.abs;
        tcs = o.tcs;
        stm = o.stm;
        resolution = o.resolution;
        quality = o.quality;
        hdr = o.hdr;
        fov = o.fov;
        masterVolume = o.masterVolume;
        musicVolume = o.musicVolume;
        sfxVolume = o.sfxVolume;
        engineAudio = o.engineAudio;
        rumble = o.rumble;
        deadzone = o.deadzone;
        cloudSave = o.cloudSave;
        if (prefs != null) {
            save();
        }
    }

    private void save() {
        prefs.edit()
                .putInt("controls", controls)
                .putFloat("difficulty", difficulty)
                .putBoolean("abs", abs)
                .putBoolean("tcs", tcs)
                .putBoolean("stm", stm)
                .putInt("resolution", resolution)
                .putInt("quality", quality)
                .putBoolean("hdr", hdr)
                .putFloat("fov", fov)
                .putFloat("masterVolume", masterVolume)
                .putFloat("musicVolume", musicVolume)
                .putFloat("sfxVolume", sfxVolume)
                .putBoolean("engineAudio", engineAudio)
                .putBoolean("rumble", rumble)
                .putFloat("deadzone", deadzone)
                .putBoolean("cloudSave", cloudSave)
                .apply();
    }

    public boolean sameAs(GameSettings o) {
        return controls == o.controls && difficulty == o.difficulty && abs == o.abs && tcs == o.tcs
                && stm == o.stm && resolution == o.resolution && quality == o.quality && hdr == o.hdr
                && fov == o.fov && masterVolume == o.masterVolume && musicVolume == o.musicVolume
                && sfxVolume == o.sfxVolume && engineAudio == o.engineAudio && rumble == o.rumble
                && deadzone == o.deadzone && cloudSave == o.cloudSave;
    }

    /** Field of view in degrees for the 3D view (60..90). */
    public float fovDegrees() {
        return 60f + fov * 30f;
    }
}
