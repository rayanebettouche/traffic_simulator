package view;

import model.CityMap;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;

public class MapEditorPanel extends JPanel {
    private CityMap cityMap;

    public MapEditorPanel(CityMap cityMap) {
        this.cityMap = cityMap;
        setBackground(new Color(45, 59, 80));
        setLayout(new BorderLayout());

        // Title
        JLabel title = new JLabel("Map Editor", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 40));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(10, 20, 20, 10));
        add(title, BorderLayout.NORTH);

        // Main panel
        JPanel editPanel = new JPanel();
        editPanel.setLayout(new GridLayout(2, 2, 10, 10));
        editPanel.setBorder(new EmptyBorder(20, 50, 20, 50));
        editPanel.setBackground(new Color(52, 73, 95));

        JButton addIntersectionButton = new JButton("Add Intersection");
        JButton addRoadButton = new JButton("Add Road");
        JButton addBuildingButton = new JButton("Add Building");
        JButton saveButton = new JButton("Save Map");

        editPanel.add(addIntersectionButton);
        editPanel.add(addRoadButton);
        editPanel.add(addBuildingButton);
        editPanel.add(saveButton);

        add(editPanel, BorderLayout.CENTER);

        // Back button
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        buttonPanel.setBackground(new Color(45, 59, 80));

        JButton backButton = new JButton("Back to Statistics");
        backButton.setFont(new Font("Arial", Font.BOLD, 15));
        backButton.setPreferredSize(new Dimension(200, 40));
        backButton.setBackground(Color.YELLOW);
        backButton.setForeground(Color.BLACK);
        backButton.addActionListener(e -> returnToStatistics());

        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void returnToStatistics() {
        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (topFrame != null) {
            topFrame.setContentPane(new StatisticsPanel(new model.Statistics()));
            topFrame.revalidate();
            topFrame.repaint();
        }
    }
}
