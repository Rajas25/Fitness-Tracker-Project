// models/User.java
package models;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.*;

public class User implements Serializable {
    private String name;
    private int age;
    private double weight;
    private double height;
    private int fitnessLevel; // 1-10
    private int goal; // 0=weight loss, 1=muscle gain, 2=endurance
    private int availableTime; // minutes
    private int intensityPreference; // 1-10
    private int experienceLevel; // 1-3
    
    private List<Workout> workoutHistory;
    private List<Meal> mealHistory;
    private int streak;
    private LocalDate lastWorkout;
    
    public User() {
        this.name = "User";
        this.age = 25;
        this.weight = 70.0;
        this.height = 170.0;
        this.fitnessLevel = 5;
        this.goal = 0;
        this.availableTime = 45;
        this.intensityPreference = 7;
        this.experienceLevel = 2;
        
        this.workoutHistory = new ArrayList<>();
        this.mealHistory = new ArrayList<>();
        this.streak = 0;
        this.lastWorkout = LocalDate.now().minusDays(1);
    }
    
    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    
    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }
    
    public int getFitnessLevel() { return fitnessLevel; }
    public void setFitnessLevel(int level) { this.fitnessLevel = level; }
    
    public int getGoal() { return goal; }
    public void setGoal(int goal) { this.goal = goal; }
    
    public int getAvailableTime() { return availableTime; }
    public void setAvailableTime(int time) { this.availableTime = time; }
    
    public int getIntensityPreference() { return intensityPreference; }
    public void setIntensityPreference(int intensity) { this.intensityPreference = intensity; }
    
    public int getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(int level) { this.experienceLevel = level; }
    
    public int getTodayCalories() {
        return mealHistory.stream()
            .filter(m -> m.getDate().equals(LocalDate.now()))
            .mapToInt(Meal::getCalories)
            .sum();
    }
    
    public int getWeeklyWorkouts() {
        LocalDate weekAgo = LocalDate.now().minusDays(7);
        return (int) workoutHistory.stream()
            .filter(w -> w.getDate().isAfter(weekAgo))
            .count();
    }
    
    public int getStreak() { return streak; }
    
    public int getWeeklyProgress() {
        int workouts = getWeeklyWorkouts();
        return Math.min(100, workouts * 20); // 5 workouts = 100%
    }
    
    public void addWorkout(Workout workout) {
        workoutHistory.add(workout);
        updateStreak(workout.getDate());
    }
    
    private void updateStreak(LocalDate workoutDate) {
        if (workoutDate.equals(LocalDate.now())) {
            if (lastWorkout.equals(LocalDate.now().minusDays(1))) {
                streak++;
            } else if (!lastWorkout.equals(LocalDate.now())) {
                streak = 1;
            }
            lastWorkout = workoutDate;
        }
    }
    
    public void addMeal(Meal meal) {
        mealHistory.add(meal);
    }
    
    public List<Workout> getWorkoutHistory() { return workoutHistory; }
    public List<Meal> getMealHistory() { return mealHistory; }
}