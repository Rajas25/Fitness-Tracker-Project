// ui/FitnessTrackerGUI.java
package main.ui;

import javax.swing.*;
import java.awt.*;
import models.User;
import ai.WorkoutRecommender;
import database.DataManager;

public class FitnessTrackerGUI extends JFrame {
    private JTabbedPane tabbedPane;
    private DashboardPanel dashboardPanel;
    private WorkoutPanel workoutPanel;
    private NutritionPanel nutritionPanel;
    private ProgressPanel progressPanel;
    
    private User currentUser;
    private WorkoutRecommender recommender;
    private DataManager dataManager;
    
    public FitnessTrackerGUI() {
        setTitle("AI Fitness Tracker");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        recommender = new WorkoutRecommender();
        dataManager = new DataManager();
        currentUser = dataManager.loadUser();
        
        initializeComponents();
        createMenuBar();
    }
    
    private void initializeComponents() {
        tabbedPane = new JTabbedPane();
        
        dashboardPanel = new DashboardPanel(currentUser);
        workoutPanel = new WorkoutPanel(currentUser, recommender);
        nutritionPanel = new NutritionPanel(currentUser);
        progressPanel = new ProgressPanel(currentUser);
        
        tabbedPane.addTab("Dashboard", dashboardPanel);
        tabbedPane.addTab("Workout Planner", workoutPanel);
        tabbedPane.addTab("Nutrition Tracker", nutritionPanel);
        tabbedPane.addTab("Progress", progressPanel);
        
        add(tabbedPane);
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("File");
        JMenuItem saveItem = new JMenuItem("Save Data");
        JMenuItem exportItem = new JMenuItem("Export Report");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        saveItem.addActionListener(e -> {
            dataManager.saveUser(currentUser);
            JOptionPane.showMessageDialog(this, "Data saved successfully!");
        });
        
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(saveItem);
        fileMenu.add(exportItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
            "AI-Powered Fitness Tracker\n" +
            "Version 1.0\n" +
            "Created with Java Swing\n\n" +
            "Features:\n" +
            "• AI-powered workout recommendations\n" +
            "• Nutrition tracking with calorie prediction\n" +
            "• Progress visualization\n" +
            "• Form analysis",
            "About",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
}