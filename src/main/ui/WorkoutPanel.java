// ui/WorkoutPanel.java
package main.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import models.User;
import models.Workout;
import ai.WorkoutRecommender;
import java.time.LocalDate;
import java.util.Map;

public class WorkoutPanel extends JPanel {
    private User user;
    private WorkoutRecommender recommender;
    private JTextArea recommendationArea;
    private JButton generateButton;
    private JButton logWorkoutButton;
    private JSpinner durationSpinner;
    private JSpinner caloriesSpinner;
    
    public WorkoutPanel(User user, WorkoutRecommender recommender) {
        this.user = user;
        this.recommender = recommender;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(240, 240, 240));
        
        createControlPanel();
        createRecommendationPanel();
        createLoggingPanel();
    }
    
    private void createControlPanel() {
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        generateButton = new JButton("Generate AI Workout Plan");
        generateButton.setFont(new Font("Arial", Font.BOLD, 14));
        generateButton.setBackground(new Color(52, 152, 219));
        generateButton.setForeground(Color.WHITE);
        generateButton.setFocusPainted(false);
        generateButton.addActionListener(e -> generateWorkoutPlan());
        
        controlPanel.add(generateButton);
        
        add(controlPanel, BorderLayout.NORTH);
    }
    
    private void createRecommendationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("AI Workout Recommendations"));
        
        recommendationArea = new JTextArea();
        recommendationArea.setEditable(false);
        recommendationArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        recommendationArea.setMargin(new Insets(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(recommendationArea);
        scrollPane.setPreferredSize(new Dimension(500, 300));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        add(panel, BorderLayout.CENTER);
    }
    
    private void createLoggingPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Log Workout"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Duration (minutes):"), gbc);
        
        gbc.gridx = 1;
        durationSpinner = new JSpinner(new SpinnerNumberModel(30, 1, 300, 5));
        panel.add(durationSpinner, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Calories Burned:"), gbc);
        
        gbc.gridx = 1;
        caloriesSpinner = new JSpinner(new SpinnerNumberModel(300, 0, 2000, 10));
        panel.add(caloriesSpinner, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        logWorkoutButton = new JButton("Log Completed Workout");
        logWorkoutButton.setBackground(new Color(46, 204, 113));
        logWorkoutButton.setForeground(Color.WHITE);
        logWorkoutButton.addActionListener(e -> logWorkout());
        panel.add(logWorkoutButton, gbc);
        
        add(panel, BorderLayout.SOUTH);
    }
    
    private void generateWorkoutPlan() {
        WorkoutRecommender.WorkoutPlan plan = recommender.recommendWorkout(user);
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== AI-GENERATED WORKOUT PLAN ===\n\n");
        
        int totalDuration = 0;
        int totalCalories = 0;
        
        for (Map.Entry<String, java.util.List<String>> entry : plan.getPlan().entrySet()) {
            sb.append(entry.getKey()).append(":\n");
            for (String workout : entry.getValue()) {
                sb.append("  • ").append(workout).append("\n");
            }
            sb.append("\n");
            
            // Estimate duration and calories
            switch(entry.getKey()) {
                case "CARDIO":
                    totalDuration += 30;
                    totalCalories += 300;
                    break;
                case "STRENGTH":
                    totalDuration += 45;
                    totalCalories += 250;
                    break;
                case "FLEXIBILITY":
                    totalDuration += 20;
                    totalCalories += 100;
                    break;
            }
        }
        
        plan.setDuration(totalDuration);
        plan.setEstimatedCalories(totalCalories);
        
        sb.append("Estimated Duration: ").append(totalDuration).append(" minutes\n");
        sb.append("Estimated Calories: ").append(totalCalories).append(" kcal\n");
        sb.append("Intensity Level: ").append(user.getIntensityPreference()).append("/10\n\n");
        
        sb.append("💡 AI Insight: This plan is optimized for your ");
        switch(user.getGoal()) {
            case 0: sb.append("weight loss"); break;
            case 1: sb.append("muscle gain"); break;
            case 2: sb.append("endurance"); break;
        }
        sb.append(" goal.\n");
        
        recommendationArea.setText(sb.toString());
        
        // Update spinners with estimated values
        durationSpinner.setValue(totalDuration);
        caloriesSpinner.setValue(totalCalories);
    }
    
    private void logWorkout() {
        int duration = (Integer) durationSpinner.getValue();
        int calories = (Integer) caloriesSpinner.getValue();
        
        Workout workout = new Workout(
            "Custom Workout",
            duration,
            calories,
            LocalDate.now()
        );
        
        user.addWorkout(workout);
        
        JOptionPane.showMessageDialog(this,
            "Workout logged successfully!\n" +
            "Duration: " + duration + " minutes\n" +
            "Calories: " + calories + " kcal\n" +
            "Current streak: " + user.getStreak() + " days!",
            "Workout Logged",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
}