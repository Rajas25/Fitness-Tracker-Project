// ui/NutritionPanel.java
package ui;

import javax.swing.*;
import java.awt.*;
import models.User;

public class NutritionPanel extends JPanel {
    public NutritionPanel(User user) {
        setLayout(new BorderLayout());
        add(new JLabel("Nutrition Tracker - Coming Soon", SwingConstants.CENTER));
    }
}

// ui/ProgressPanel.java
package ui;

import javax.swing.*;
import java.awt.*;
import models.User;

public class ProgressPanel extends JPanel {
    public ProgressPanel(User user) {
        setLayout(new BorderLayout());
        add(new JLabel("Progress Tracking - Coming Soon", SwingConstants.CENTER));
    }
}