// ui/DashboardPanel.java
package main.ui;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import models.User;

public class DashboardPanel extends JPanel {
    private User user;
    private JLabel welcomeLabel;
    private JLabel calorieSummary;
    private JLabel workoutSummary;
    private JLabel streakLabel;
    private JProgressBar weeklyGoalProgress;
    
    public DashboardPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(240, 240, 240));
        
        createTopPanel();
        createCenterPanel();
        createBottomPanel();
    }
    
    private void createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(52, 152, 219));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        welcomeLabel = new JLabel("Welcome back, " + user.getName() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        welcomeLabel.setForeground(Color.WHITE);
        
        JLabel dateLabel = new JLabel(LocalDate.now().toString());
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        dateLabel.setForeground(Color.WHITE);
        
        topPanel.add(welcomeLabel, BorderLayout.WEST);
        topPanel.add(dateLabel, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);
    }
    
    private void createCenterPanel() {
        JPanel centerPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        centerPanel.setBackground(new Color(240, 240, 240));
        
        // Calories Card
        JPanel caloriesCard = createStatsCard(
            "Calories",
            String.valueOf(user.getTodayCalories()),
            "🔥",
            new Color(230, 126, 34)
        );
        
        // Workouts Card
        JPanel workoutsCard = createStatsCard(
            "Workouts",
            String.valueOf(user.getWeeklyWorkouts()),
            "💪",
            new Color(52, 152, 219)
        );
        
        // Streak Card
        JPanel streakCard = createStatsCard(
            "Day Streak",
            String.valueOf(user.getStreak()),
            "⚡",
            new Color(46, 204, 113)
        );
        
        centerPanel.add(caloriesCard);
        centerPanel.add(workoutsCard);
        centerPanel.add(streakCard);
        
        add(centerPanel, BorderLayout.CENTER);
    }
    
    private JPanel createStatsCard(String title, String value, String emoji, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        titleLabel.setForeground(Color.GRAY);
        
        JLabel valueLabel = new JLabel(emoji + " " + value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 32));
        valueLabel.setForeground(color);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        bottomPanel.setBackground(new Color(240, 240, 240));
        
        // Weekly progress
        JPanel progressPanel = new JPanel(new BorderLayout(5, 5));
        progressPanel.setBackground(Color.WHITE);
        progressPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel progressTitle = new JLabel("Weekly Goal Progress");
        progressTitle.setFont(new Font("Arial", Font.BOLD, 16));
        
        weeklyGoalProgress = new JProgressBar(0, 100);
        weeklyGoalProgress.setValue(user.getWeeklyProgress());
        weeklyGoalProgress.setStringPainted(true);
        weeklyGoalProgress.setString(user.getWeeklyProgress() + "%");
        weeklyGoalProgress.setForeground(new Color(46, 204, 113));
        weeklyGoalProgress.setPreferredSize(new Dimension(0, 30));
        
        progressPanel.add(progressTitle, BorderLayout.NORTH);
        progressPanel.add(weeklyGoalProgress, BorderLayout.CENTER);
        
        bottomPanel.add(progressPanel, BorderLayout.CENTER);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
}