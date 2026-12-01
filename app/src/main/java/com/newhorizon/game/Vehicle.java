
package com.newhorizon.game;

public class Vehicle {

    private String name = "APEX GT";
    private String category = "HYPERCAR";
    private String paint = "MIDNIGHT TITANIUM";

    private int horsepower = 850;
    private int upgradeLevel = 1;

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getPaint() {
        return paint;
    }

    public int getHorsepower() {
        return horsepower;
    }

    public int getUpgradeLevel() {
        return upgradeLevel;
    }

    public void setPaint(String colour) {
        paint = colour;
    }

    public void upgrade() {
        upgradeLevel++;

        horsepower += 50;
    }
}
