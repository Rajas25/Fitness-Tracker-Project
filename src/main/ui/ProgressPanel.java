// ui/ProgressPanel.java
package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import models.User;
import models.Progress;
import models.Workout;
import ai.FormAnalyzer;
import ai.CaloriePredictor;

public class ProgressPanel extends JPanel {
    private User user;
    private Progress progress;
    private FormAnalyzer formAnalyzer;
    private CaloriePredictor caloriePredictor;
    
    private JTabbedPane tabbedPane;
    private JTable workoutTable;
    private DefaultTableModel tableModel;
    private JTextArea statisticsArea;
    private JTextArea formAnalysisArea;
    private JComboBox<String> exerciseSelector;
    private JSpinner repsSpinner;
    private JSpinner setsSpinner;
    private JSpinner effortSpinner;
    
    public ProgressPanel(User user) {
        this.user = user;
        this.progress = new Progress();
        this.formAnalyzer = new FormAnalyzer();
        this.caloriePredictor = new CaloriePredictor();
        
        setLayout(new BorderLayout());
        setBackground(new Color(240, 240, 240));
        
        createTabbedPane();
    }
    
    private void createTabbedPane() {
        tabbedPane = new JTabbedPane();
        
        tabbedPane.addTab("Workout History", createWorkoutHistoryPanel());
        tabbedPane.addTab("Statistics", createStatisticsPanel());
        tabbedPane.addTab("Form Analyzer", createFormAnalyzerPanel());
        tabbedPane.addTab("Body Metrics", createBodyMetricsPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private JPanel createWorkoutHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Create table
        String[] columns = {"Date", "Workout Type", "Duration (min)", "Calories", "Intensity"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        workoutTable = new JTable(tableModel);
        workoutTable.setFont(new Font("Arial", Font.PLAIN, 12));
        workoutTable.setRowHeight(25);
        workoutTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(workoutTable);
        
        // Control panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlPanel.setBackground(Color.WHITE);
        
        JButton refreshButton = new JButton("Refresh History");
        refreshButton.addActionListener(e -> refreshWorkoutHistory());
        
        JButton exportButton = new JButton("Export Data");
        exportButton.addActionListener(e -> exportWorkoutData());
        
        controlPanel.add(refreshButton);
        controlPanel.add(exportButton);
        
        panel.add(controlPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Summary panel
        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        summaryPanel.setBackground(Color.WHITE);
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        summaryPanel.add(createSummaryCard("Total Workouts", "0"));
        summaryPanel.add(createSummaryCard("Total Duration", "0 min"));
        summaryPanel.add(createSummaryCard("Total Calories", "0 kcal"));
        summaryPanel.add(createSummaryCard("Avg. Intensity", "0/10"));
        
        panel.add(summaryPanel, BorderLayout.SOUTH);
        
        refreshWorkoutHistory();
        
        return panel;
    }
    
    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        statisticsArea = new JTextArea();
        statisticsArea.setEditable(false);
        statisticsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statisticsArea.setMargin(new Insets(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(statisticsArea);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton generateButton = new JButton("Generate Statistics");
        generateButton.addActionListener(e -> generateStatistics());
        
        JButton predictButton = new JButton("Predict Future Progress");
        predictButton.addActionListener(e -> predictFutureProgress());
        
        buttonPanel.add(generateButton);
        buttonPanel.add(predictButton);
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createFormAnalyzerPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Input panel
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(BorderFactory.createTitledBorder("Exercise Details"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Exercise selector
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Exercise:"), gbc);
        
        gbc.gridx = 1;
        String[] exercises = {"Squat", "Push-up", "Deadlift", "Running", "Bench Press", "Other"};
        exerciseSelector = new JComboBox<>(exercises);
        inputPanel.add(exerciseSelector, gbc);
        
        // Sets
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Sets:"), gbc);
        
        gbc.gridx = 1;
        setsSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
        inputPanel.add(setsSpinner, gbc);
        
        // Reps
        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("Reps per set:"), gbc);
        
        gbc.gridx = 1;
        repsSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 50, 1));
        inputPanel.add(repsSpinner, gbc);
        
        // Perceived effort
        gbc.gridx = 0; gbc.gridy = 3;
        inputPanel.add(new JLabel("Perceived Effort (1-10):"), gbc);
        
        gbc.gridx = 1;
        effortSpinner = new JSpinner(new SpinnerNumberModel(7, 1, 10, 1));
        inputPanel.add(effortSpinner, gbc);
        
        // Analyze button
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JButton analyzeButton = new JButton("Analyze Form");
        analyzeButton.setBackground(new Color(52, 152, 219));
        analyzeButton.setForeground(Color.WHITE);
        analyzeButton.addActionListener(e -> analyzeForm());
        inputPanel.add(analyzeButton, gbc);
        
        // Results area
        formAnalysisArea = new JTextArea();
        formAnalysisArea.setEditable(false);
        formAnalysisArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        formAnalysisArea.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane resultScroll = new JScrollPane(formAnalysisArea);
        resultScroll.setBorder(BorderFactory.createTitledBorder("Form Analysis Results"));
        
        panel.add(inputPanel, BorderLayout.NORTH);
        panel.add(resultScroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createBodyMetricsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(BorderFactory.createTitledBorder("Record Metrics"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Weight
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Weight (kg):"), gbc);
        
        gbc.gridx = 1;
        JSpinner weightSpinner = new JSpinner(new SpinnerNumberModel(70.0, 30.0, 200.0, 0.1));
        inputPanel.add(weightSpinner, gbc);
        
        // Body fat
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Body Fat %:"), gbc);
        
        gbc.gridx = 1;
        JSpinner bodyFatSpinner = new JSpinner(new SpinnerNumberModel(20.0, 5.0, 50.0, 0.5));
        inputPanel.add(bodyFatSpinner, gbc);
        
        // Resting heart rate
        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("Resting Heart Rate:"), gbc);
        
        gbc.gridx = 1;
        JSpinner hrSpinner = new JSpinner(new SpinnerNumberModel(70, 40, 120, 1));
        inputPanel.add(hrSpinner, gbc);
        
        // Notes
        gbc.gridx = 0; gbc.gridy = 3;
        inputPanel.add(new JLabel("Notes:"), gbc);
        
        gbc.gridx = 1;
        JTextField notesField = new JTextField(20);
        inputPanel.add(notesField, gbc);
        
        // Record button
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JButton recordButton = new JButton("Record Metrics");
        recordButton.setBackground(new Color(46, 204, 113));
        recordButton.setForeground(Color.WHITE);
        recordButton.addActionListener(e -> {
            double weight = (Double) weightSpinner.getValue();
            double bodyFat = (Double) bodyFatSpinner.getValue();
            int hr = (Integer) hrSpinner.getValue();
            String notes = notesField.getText();
            
            // Calculate muscle mass (simplified)
            double muscleMass = weight * (1 - bodyFat / 100) * 0.45;
            
            Progress.ProgressEntry entry = new Progress.ProgressEntry(
                LocalDate.now(), weight, bodyFat, muscleMass, hr, notes
            );
            
            progress.addEntry(entry);
            
            JOptionPane.showMessageDialog(panel,
                "Metrics recorded successfully!\n" +
                "Weight: " + weight + " kg\n" +
                "Body Fat: " + bodyFat + "%\n" +
                "Muscle Mass: " + String.format("%.1f", muscleMass) + " kg",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );
            
            notesField.setText("");
        });
        inputPanel.add(recordButton, gbc);
        
        panel.add(inputPanel, BorderLayout.NORTH);
        
        // Add some info text
        JTextArea infoArea = new JTextArea(
            "📊 Tracking your body metrics helps monitor progress over time.\n" +
            "📈 Regular measurements provide valuable insights into your fitness journey.\n" +
            "💪 AI will analyze trends and provide personalized recommendations."
        );
        infoArea.setEditable(false);
        infoArea.setBackground(new Color(240, 248, 255));
        infoArea.setFont(new Font("Arial", Font.PLAIN, 12));
        infoArea.setMargin(new Insets(10, 10, 10, 10));
        infoArea.setBorder(BorderFactory.createLineBorder(new Color(52, 152, 219)));
        
        panel.add(infoArea, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createSummaryCard(String title, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(245, 245, 245));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        titleLabel.setForeground(Color.GRAY);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void refreshWorkoutHistory() {
        tableModel.setRowCount(0);
        
        List<Workout> workouts = user.getWorkoutHistory();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        int totalWorkouts = workouts.size();
        int totalDuration = 0;
        int totalCalories = 0;
        int totalIntensity = 0;
        
        for (Workout workout : workouts) {
            Object[] row = {
                workout.getDate().format(formatter),
                workout.getType(),
                workout.getDuration(),
                workout.getCaloriesBurned(),
                calculateIntensity(workout)
            };
            tableModel.addRow(row);
            
            totalDuration += workout.getDuration();
            totalCalories += workout.getCaloriesBurned();
            totalIntensity += calculateIntensity(workout);
        }
        
        // Update summary cards
        Component[] cards = ((JPanel) ((JPanel) tabbedPane.getComponentAt(0))
            .getComponent(2)).getComponents();
        
        if (cards.length >= 4) {
            ((JLabel) ((JPanel) cards[0]).getComponent(1)).setText(String.valueOf(totalWorkouts));
            ((JLabel) ((JPanel) cards[1]).getComponent(1)).setText(totalDuration + " min");
            ((JLabel) ((JPanel) cards[2]).getComponent(1)).setText(totalCalories + " kcal");
            
            double avgIntensity = totalWorkouts > 0 ? 
                (double) totalIntensity / totalWorkouts : 0;
            ((JLabel) ((JPanel) cards[3]).getComponent(1))
                .setText(String.format("%.1f/10", avgIntensity));
        }
    }
    
    private int calculateIntensity(Workout workout) {
        // Simple intensity calculation based on calories per minute
        double calsPerMin = (double) workout.getCaloriesBurned() / workout.getDuration();
        if (calsPerMin > 15) return 9;
        if (calsPerMin > 12) return 8;
        if (calsPerMin > 9) return 7;
        if (calsPerMin > 6) return 6;
        if (calsPerMin > 3) return 5;
        return 4;
    }
    
    private void exportWorkoutData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("workout_history.csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (java.io.PrintWriter writer = new java.io.PrintWriter(fileChooser.getSelectedFile())) {
                writer.println("Date,Type,Duration,Calories,Intensity");
                
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        writer.print(tableModel.getValueAt(i, j));
                        if (j < tableModel.getColumnCount() - 1) writer.print(",");
                    }
                    writer.println();
                }
                
                JOptionPane.showMessageDialog(this, "Data exported successfully!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Error exporting data: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void generateStatistics() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== FITNESS STATISTICS ===\n\n");
        
        List<Workout> workouts = user.getWorkoutHistory();
        
        if (workouts.isEmpty()) {
            sb.append("No workout data available yet.\n");
            sb.append("Start logging workouts to see statistics!\n");
        } else {
            // Calculate statistics
            int totalWorkouts = workouts.size();
            int totalDuration = workouts.stream().mapToInt(Workout::getDuration).sum();
            int totalCalories = workouts.stream().mapToInt(Workout::getCaloriesBurned).sum();
            double avgDuration = (double) totalDuration / totalWorkouts;
            double avgCalories = (double) totalCalories / totalWorkouts;
            
            sb.append("Total Workouts: ").append(totalWorkouts).append("\n");
            sb.append("Total Duration: ").append(totalDuration).append(" minutes (")
              .append(String.format("%.1f", totalDuration / 60.0)).append(" hours)\n");
            sb.append("Total Calories Burned: ").append(totalCalories).append(" kcal\n\n");
            
            sb.append("Average Duration: ").append(String.format("%.1f", avgDuration))
              .append(" minutes\n");
            sb.append("Average Calories: ").append(String.format("%.0f", avgCalories))
              .append(" kcal\n");
            sb.append("Average Calories/Min: ").append(String.format("%.1f", avgCalories / avgDuration))
              .append(" kcal/min\n\n");
            
            // Weekly averages
            LocalDate weekAgo = LocalDate.now().minusDays(7);
            long weeklyWorkouts = workouts.stream()
                .filter(w -> w.getDate().isAfter(weekAgo))
                .count();
            
            sb.append("Last 7 Days:\n");
            sb.append("  Workouts: ").append(weeklyWorkouts).append("\n");
            sb.append("  Average: ").append(String.format("%.1f", weeklyWorkouts / 7.0))
              .append(" per day\n\n");
            
            // AI-generated insights
            sb.append("🤖 AI INSIGHTS:\n");
            if (weeklyWorkouts >= 5) {
                sb.append("  Excellent consistency! You're in the top 10% of users.\n");
            } else if (weeklyWorkouts >= 3) {
                sb.append("  Good consistency. Try adding one more workout per week.\n");
            } else {
                sb.append("  Consider increasing workout frequency for better results.\n");
            }
            
            if (avgCalories / avgDuration > 10) {
                sb.append("  High intensity workouts detected - great for fitness gains!\n");
            } else if (avgCalories / avgDuration < 5) {
                sb.append("  Try increasing workout intensity for better results.\n");
            }
        }
        
        // Body metrics if available
        if (!progress.getEntries().isEmpty()) {
            sb.append("\n📊 BODY METRICS TREND:\n");
            double weightChange = progress.getWeightChange();
            sb.append("  Weight Change: ").append(String.format("%+.1f", weightChange))
              .append(" kg\n");
            
            if (weightChange < -2) {
                sb.append("  Great progress on weight loss!\n");
            } else if (weightChange > 2) {
                sb.append("  Weight gain detected - check if this aligns with goals.\n");
            }
        }
        
        statisticsArea.setText(sb.toString());
    }
    
    private void predictFutureProgress() {
        List<Workout> workouts = user.getWorkoutHistory();
        
        if (workouts.size() < 3) {
            JOptionPane.showMessageDialog(this,
                "Need at least 3 workouts to make predictions.\n" +
                "Continue logging workouts for better AI predictions!",
                "Insufficient Data",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        StringBuilder sb = new StringBuilder(statisticsArea.getText());
        sb.append("\n=== 🔮 AI PREDICTIONS ===\n\n");
        
        // Simple trend analysis
        int recentWorkouts = (int) workouts.stream()
            .filter(w -> w.getDate().isAfter(LocalDate.now().minusDays(30)))
            .count();
        
        double predictedMonthlyWorkouts = recentWorkouts * 2;
        
        sb.append("Based on your current pace:\n");
        sb.append("• Predicted workouts this month: ")
          .append(String.format("%.0f", predictedMonthlyWorkouts)).append("\n");
        sb.append("• Estimated monthly calories burned: ")
          .append(String.format("%.0f", predictedMonthlyWorkouts * 300)).append(" kcal\n");
        
        if (predictedMonthlyWorkouts >= 16) {
            sb.append("• Fitness level projection: Significant improvement expected\n");
            sb.append("• Weight change prediction: -2 to -4 kg per month\n");
        } else if (predictedMonthlyWorkouts >= 12) {
            sb.append("• Fitness level projection: Moderate improvement expected\n");
            sb.append("• Weight change prediction: -1 to -2 kg per month\n");
        } else {
            sb.append("• Fitness level projection: Maintain current level\n");
            sb.append("• Recommendation: Increase frequency for better results\n");
        }
        
        sb.append("\n💡 AI Recommendation: ");
        if (user.getGoal() == 0) { // Weight loss
            sb.append("Focus on consistency and gradual calorie deficit.");
        } else if (user.getGoal() == 1) { // Muscle gain
            sb.append("Ensure adequate protein intake and progressive overload.");
        } else { // Endurance
            sb.append("Gradually increase workout duration for better endurance.");
        }
        
        statisticsArea.setText(sb.toString());
    }
    
    private void analyzeForm() {
        String exercise = (String) exerciseSelector.getSelectedItem();
        int sets = (Integer) setsSpinner.getValue();
        int reps = (Integer) repsSpinner.getValue();
        int effort = (Integer) effortSpinner.getValue();
        
        FormAnalyzer.FormAnalysis analysis = formAnalyzer.analyzeForm(
            exercise.toLowerCase(), reps, sets, effort
        );
        
        formAnalysisArea.setText(analysis.toString());
        
        // Add AI-powered tips
        formAnalysisArea.append("\n\n🤖 ADDITIONAL AI TIPS:\n");
        if (analysis.formScore < 70) {
            formAnalysisArea.append("• Consider working with lighter weight until form improves\n");
            formAnalysisArea.append("• Practice the movement without weight first\n");
        }
        
        // Predict calories for this workout
        int predictedCalories = caloriePredictor.predictCalories(
            user.getWeight(), user.getHeight(), user.getAge(),
            effort / 10.0, sets * reps / 2
        );
        
        formAnalysisArea.append("\n📊 Estimated Calories: ~" + predictedCalories + " kcal");
    }
}