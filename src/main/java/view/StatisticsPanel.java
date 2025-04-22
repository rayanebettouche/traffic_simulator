package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import model.Statistics;

/**
 * Class for the statistics view of the traffic
 */
class StatisticsPanel extends JPanel {

    private Statistics statistics;
    private JLabel averageDistanceLabel;
    private JLabel averageTravelTimeLabel;
    private JLabel fuelConsumptionLabel;
    private JLabel averageSpeedLabel;
    private JLabel averageWaitLabel;
    private JLabel trafficJamLabel;
    private JLabel roadTraversalTimeLabel;
    //statistics for the vehicls;
    private JLabel distance_to_end;
    private JLabel width;
    private JLabel height;
    private JLabel speed;
    private JLabel traveledDistance;
    private JLabel time_to_end;
   
    private JScrollPane scrollPane;

    /**
     * Constructs a StatisticsPanel with the given statistics
     *
     * @param statistics statistics model containing the stats to display
     */
    public StatisticsPanel(Statistics statistics) {
        super();
        this.statistics = statistics;
        setBackground(new Color(45, 59, 80));
        // Title label
        JLabel title = new JLabel("Statistics");
        title.setFont(new Font("Arial", Font.BOLD, 40));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);
        title.setBorder(new EmptyBorder(20, 20, 20, 10));
        setLayout(new BorderLayout());
        add(title, BorderLayout.NORTH);

        // Panel for statistics labels
        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setBorder(new EmptyBorder(10, 20, 20, 10));
        statsPanel.setBackground(new Color(52, 73, 95));
        String[] option = { "Road statistics", "Vehicles statiistics", "Buildings statics", "Intersections statistics",
                "Autre" };
        JComboBox<String> options = new JComboBox<>(option);
        options.setMaximumSize(new Dimension(500, 40));
        options.setVisible(true);

        // Initialize labels with padding
        averageDistanceLabel = createStyledLabel();
        averageTravelTimeLabel = createStyledLabel();
        fuelConsumptionLabel = createStyledLabel();
        averageSpeedLabel = createStyledLabel();
        averageWaitLabel = createStyledLabel();
        trafficJamLabel = createStyledLabel();
        roadTraversalTimeLabel = createStyledLabel();

        // Add labels to the statPanel
        statsPanel.add(options);
        statsPanel.add(averageDistanceLabel);
        statsPanel.add(averageTravelTimeLabel);
        statsPanel.add(fuelConsumptionLabel);
        statsPanel.add(averageSpeedLabel);
        statsPanel.add(averageWaitLabel);
        statsPanel.add(trafficJamLabel);
        statsPanel.add(roadTraversalTimeLabel);

        add(statsPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        buttonPanel.setBackground(new Color(45, 59, 80));

        JButton menuButton = new JButton("Menu");
        menuButton.setFont(new Font("Arial", Font.BOLD, 15));
        menuButton.setPreferredSize(new Dimension(200, 40));
        menuButton.setBackground(Color.YELLOW);
        menuButton.setForeground(Color.BLACK);
        menuButton.addActionListener(e -> returnToMenu());

        buttonPanel.add(menuButton);
        add(buttonPanel, BorderLayout.SOUTH);

        updateStatistics();
    }

    /**
     * Updates the statistics displayed in the panel
     */
    public void updateStatistics() {
        averageDistanceLabel.setText("Average Distance Traveled: " + statistics.getAverageTravelDistance());
        averageTravelTimeLabel.setText("Average Travel Time: " + statistics.getAverageTravelTime());
        fuelConsumptionLabel.setText("Average Fuel Consumption: " + statistics.getAverageFuelConsumption());
        averageSpeedLabel.setText("Average Speed: " + statistics.getAverageSpeed());
        averageWaitLabel.setText("Average Waiting Time: " + statistics.getAverageWaitingTime());
        List<String> trafficJamRoads = statistics.getTrafficJamRoads();
        if (trafficJamRoads.isEmpty()) {
            trafficJamLabel.setText("No Traffic Jams");
        } else {
            StringBuilder html = new StringBuilder("<html><b> Traffic Jam Roads:</b><br>");
            for (String road : trafficJamRoads) {
                html.append("• ").append(road).append("<br>");
            }
            html.append("</html>");
            trafficJamLabel.setText(html.toString());
        }
    }

    /**
     * Creates a styled JLabel for displaying statistics
     *
     * @return a formatted JLabel instance
     */
    private JLabel createStyledLabel() {
        JLabel label = new JLabel();
        label.setFont(new Font("Arial", Font.PLAIN, 15));
        label.setForeground(Color.WHITE);
        label.setBorder(new EmptyBorder(10, 0, 10, 0));
        return label;
    }

    public JScrollPane getScrollPane() {
        if (scrollPane == null) {
            scrollPane = new JScrollPane(this);
            scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        }
        return scrollPane;
    }

    /**
     * Returns to the menu
     */
    private void returnToMenu() {
        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (topFrame != null) {
            topFrame.setContentPane(new WelcomePanel());
            topFrame.revalidate();
            topFrame.repaint();
        }
    }
}