// ai/WorkoutRecommender.java
package ai;

import java.util.*;
import models.User;

public class WorkoutRecommender {
    private SimpleNeuralNetwork neuralNetwork;
    private Map<String, List<String>> workoutDatabase;
    private Random random;
    
    public WorkoutRecommender() {
        this.neuralNetwork = new SimpleNeuralNetwork(5, 8, 3);
        this.random = new Random();
        initializeWorkoutDatabase();
        trainModel();
    }
    
    private void initializeWorkoutDatabase() {
        workoutDatabase = new HashMap<>();
        
        workoutDatabase.put("CARDIO", Arrays.asList(
            "Running - 30 mins", "Cycling - 45 mins", "Jump Rope - 15 mins",
            "Swimming - 30 mins", "HIIT - 20 mins", "Elliptical - 40 mins"
        ));
        
        workoutDatabase.put("STRENGTH", Arrays.asList(
            "Push-ups - 3x15", "Pull-ups - 3x8", "Bench Press - 3x10",
            "Squats - 3x12", "Deadlifts - 3x8", "Shoulder Press - 3x10"
        ));
        
        workoutDatabase.put("FLEXIBILITY", Arrays.asList(
            "Yoga - 30 mins", "Dynamic Stretching - 15 mins",
            "Static Stretching - 20 mins", "Pilates - 30 mins"
        ));
        
        workoutDatabase.put("HIIT", Arrays.asList(
            "Burpees - 3x15", "Mountain Climbers - 3x20",
            "Jump Squats - 3x12", "High Knees - 3x30 sec"
        ));
    }
    
    private void trainModel() {
        // Generate synthetic training data
        double[][] inputs = new double[100][5];
        double[][] targets = new double[100][3];
        
        for (int i = 0; i < 100; i++) {
            // Input features: [fitness_level, goal, time_available, intensity_preference, experience]
            inputs[i][0] = random.nextDouble(); // fitness level (0-1)
            inputs[i][1] = random.nextInt(3) / 3.0; // goal: 0=weight loss, 1=muscle gain, 2=endurance
            inputs[i][2] = random.nextInt(60) / 60.0; // time available in mins
            inputs[i][3] = random.nextDouble(); // intensity preference
            inputs[i][4] = random.nextInt(3) / 3.0; // experience level
            
            // Target: [cardio_score, strength_score, flexibility_score]
            targets[i][0] = calculateCardioScore(inputs[i]);
            targets[i][1] = calculateStrengthScore(inputs[i]);
            targets[i][2] = calculateFlexibilityScore(inputs[i]);
        }
        
        neuralNetwork.train(inputs, targets, 1000, 0.01);
    }
    
    private double calculateCardioScore(double[] features) {
        double score = features[0] * 0.3 + features[2] * 0.4 + features[3] * 0.3;
        if (features[1] == 0 || features[1] == 2.0/3.0) score += 0.2;
        return Math.min(1.0, Math.max(0.0, score));
    }
    
    private double calculateStrengthScore(double[] features) {
        double score = features[0] * 0.2 + features[3] * 0.5 + features[4] * 0.3;
        if (features[1] == 1.0/3.0) score += 0.3;
        return Math.min(1.0, Math.max(0.0, score));
    }
    
    private double calculateFlexibilityScore(double[] features) {
        double score = features[0] * 0.4 + (1 - features[3]) * 0.4 + features[4] * 0.2;
        return Math.min(1.0, Math.max(0.0, score));
    }
    
    public WorkoutPlan recommendWorkout(User user) {
        double[] features = {
            user.getFitnessLevel() / 10.0,
            user.getGoal() / 3.0,
            user.getAvailableTime() / 60.0,
            user.getIntensityPreference() / 10.0,
            user.getExperienceLevel() / 3.0
        };
        
        double[] predictions = neuralNetwork.predict(features);
        
        WorkoutPlan plan = new WorkoutPlan();
        
        // Select workouts based on predictions
        if (predictions[0] > 0.5) {
            plan.addWorkouts("CARDIO", selectRandomWorkouts("CARDIO", 2));
        }
        if (predictions[1] > 0.5) {
            plan.addWorkouts("STRENGTH", selectRandomWorkouts("STRENGTH", 2));
        }
        if (predictions[2] > 0.5) {
            plan.addWorkouts("FLEXIBILITY", selectRandomWorkouts("FLEXIBILITY", 1));
        }
        
        return plan;
    }
    
    private List<String> selectRandomWorkouts(String category, int count) {
        List<String> workouts = workoutDatabase.get(category);
        List<String> selected = new ArrayList<>();
        List<String> copy = new ArrayList<>(workouts);
        
        for (int i = 0; i < Math.min(count, workouts.size()); i++) {
            int index = random.nextInt(copy.size());
            selected.add(copy.remove(index));
        }
        
        return selected;
    }
    
    public static class WorkoutPlan {
        private Map<String, List<String>> plan;
        private int estimatedCalories;
        private int duration;
        
        public WorkoutPlan() {
            this.plan = new HashMap<>();
        }
        
        public void addWorkouts(String category, List<String> workouts) {
            plan.put(category, workouts);
        }
        
        public Map<String, List<String>> getPlan() { return plan; }
        public int getEstimatedCalories() { return estimatedCalories; }
        public int getDuration() { return duration; }
        
        public void setEstimatedCalories(int calories) { this.estimatedCalories = calories; }
        public void setDuration(int duration) { this.duration = duration; }
    }
}