package main.ui;

import javax.swing.*;
import java.awt.*;
import models.User;

public class NutritionPanel extends JPanel {
    public NutritionPanel(User user) {
        setLayout(new BorderLayout());
        add(new JLabel("Nutrition Tracker - Coming Soon", SwingConstants.CENTER));
    }
}