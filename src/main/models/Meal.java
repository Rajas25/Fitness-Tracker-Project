// models/Meal.java
package models;

import java.io.Serializable;
import java.time.LocalDate;

public class Meal implements Serializable {
    private String name;
    private int calories;
    private int protein;
    private int carbs;
    private int fat;
    private LocalDate date;
    
    public Meal(String name, int calories, int protein, int carbs, int fat, LocalDate date) {
        this.name = name;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
        this.date = date;
    }
    
    public String getName() { return name; }
    public int getCalories() { return calories; }
    public int getProtein() { return protein; }
    public int getCarbs() { return carbs; }
    public int getFat() { return fat; }
    public LocalDate getDate() { return date; }
}