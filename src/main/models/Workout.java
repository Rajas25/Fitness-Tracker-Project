// models/Workout.java
package models;

import java.io.Serializable;
import java.time.LocalDate;

public class Workout implements Serializable {
    private String type;
    private int duration;
    private int caloriesBurned;
    private LocalDate date;
    
    public Workout(String type, int duration, int caloriesBurned, LocalDate date) {
        this.type = type;
        this.duration = duration;
        this.caloriesBurned = caloriesBurned;
        this.date = date;
    }
    
    public String getType() { return type; }
    public int getDuration() { return duration; }
    public int getCaloriesBurned() { return caloriesBurned; }
    public LocalDate getDate() { return date; }
}