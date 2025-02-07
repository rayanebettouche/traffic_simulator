package view;

import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

class StatisticsPanel extends JPanel {
    public StatisticsPanel() {
        super();
        JLabel title = new JLabel("Statistics");
        title.setFont(new Font("Arial", Font.BOLD, 40));
        title.setAlignmentX(CENTER_ALIGNMENT);
        title.setBorder(new EmptyBorder(10, 20, 20, 10));
        add(title);
    }
}