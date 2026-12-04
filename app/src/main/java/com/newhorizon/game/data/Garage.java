package com.newhorizon.game.data;

import android.content.SharedPreferences;

import com.newhorizon.game.R;

/** The player's cars and which one is active. */
public class Garage {
    private final SharedPreferences prefs;
    private final Car[] cars;
    private int active;

    public Garage(SharedPreferences prefs) {
        this.prefs = prefs;
        cars = new Car[] {
                new Car("apex", "APEX GT", "PERFORMANCE HYPERCAR", R.drawable.car_thumb_0, 850, 352f, 2.6f,
                        0.78f, 0, "NH 024"),
                new Car("solar", "SOLAR RX", "SUPERCAR", R.drawable.car_thumb_1, 640, 325f, 3.1f, 0.74f, 2,
                        "NH 117"),
                new Car("phantom", "PHANTOM S", "GRAND TOURER", R.drawable.car_thumb_2, 590, 315f, 3.4f,
                        0.70f, 1, "NH 305"),
                new Car("aurora", "AURORA GT", "HYPERCAR", R.drawable.car_thumb_3, 780, 340f, 2.8f, 0.76f, 3,
                        "NH 452"),
        };
        for (Car c : cars) {
            c.deserialize(prefs.getString("car." + c.id, null), prefs.getString("plate." + c.id, null));
        }
        active = Math.max(0, Math.min(cars.length - 1, prefs.getInt("activeCar", 0)));
    }

    public Car[] all() {
        return cars;
    }

    public Car get(int index) {
        return cars[index];
    }

    public int size() {
        return cars.length;
    }

    public int activeIndex() {
        return active;
    }

    public Car active() {
        return cars[active];
    }

    public void setActive(int index) {
        active = Math.max(0, Math.min(cars.length - 1, index));
        prefs.edit().putInt("activeCar", active).apply();
    }

    public void save(Car car) {
        prefs.edit()
                .putString("car." + car.id, car.serialize())
                .putString("plate." + car.id, car.plate)
                .apply();
    }
}
