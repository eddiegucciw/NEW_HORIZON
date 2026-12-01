
package com.newhorizon.game;

public class CharacterSystem {

    public enum Gender {
        MALE,
        FEMALE
    }

    private Gender gender = Gender.MALE;

    private String outfit = "HORIZON ELITE";
    private String appearance = "DEFAULT";
    private String identity = "UNKNOWN";

    public void selectGender(Gender value) {
        if (value != null) {
            gender = value;
        }
    }

    public void setOutfit(String value) {
        outfit = value;
    }

    public void setAppearance(String value) {
        appearance = value;
    }

    public Gender getGender() {
        return gender;
    }

    public String getOutfit() {
        return outfit;
    }

    public String getAppearance() {
        return appearance;
    }

    public String getIdentity() {
        return identity;
    }

    public void setIdentity(String value) {
        identity = value;
    }
}

