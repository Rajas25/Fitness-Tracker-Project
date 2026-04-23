package main.ui;

import javax.swing.*;
import java.awt.*;
import models.User;

public class ProgressPanel extends JPanel {
    public ProgressPanel(User user) {
        setLayout(new BorderLayout());
        add(new JLabel("Progress Tracking - Coming Soon", SwingConstants.CENTER));
    }
}