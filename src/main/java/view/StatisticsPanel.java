package view;

import java.awt.Color;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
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
    private JScrollPane scrollPane;

    /**
     * Constructs a StatisticsPanel with the given statistics
     *
     * @param statistics statistics model containing the stats to display
     */
    public StatisticsPanel(Statistics statistics) {
        super();
        this.statistics = statistics;

        // Title label
        JLabel title = new JLabel("Statistics");
        title.setFont(new Font("Arial", Font.BOLD, 40));
        title.setAlignmentX(CENTER_ALIGNMENT);
        title.setBorder(new EmptyBorder(10, 20, 20, 10));
        setLayout(new BorderLayout());
        add(title, BorderLayout.NORTH);

        // Panel for statistics labels
        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setBorder(new EmptyBorder(10, 20, 20, 10));

        // Initialize labels with padding
        averageDistanceLabel = createLabelWithPadding();
        averageTravelTimeLabel = createLabelWithPadding();
        fuelConsumptionLabel = createLabelWithPadding();
        averageSpeedLabel = createLabelWithPadding();
        averageWaitLabel = createLabelWithPadding();
        trafficJamLabel = createLabelWithPadding();
        roadTraversalTimeLabel = createLabelWithPadding();

        // Add labels to the statPanel
        statsPanel.add(averageDistanceLabel);
        statsPanel.add(averageTravelTimeLabel);
        statsPanel.add(fuelConsumptionLabel);
        statsPanel.add(averageSpeedLabel);
        statsPanel.add(averageWaitLabel);
        statsPanel.add(trafficJamLabel);
        statsPanel.add(roadTraversalTimeLabel);

        add(statsPanel, BorderLayout.CENTER);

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
        trafficJamLabel.setText("<html>" + "Traffic jam roads:" + String.join("<br>", trafficJamRoads) + "</html>");
    }

    /**
     * Creates a JLabel with padding
     *
     * @return a new JLabel instance
     */
    private JLabel createLabelWithPadding() {
        JLabel label = new JLabel();
        label.setBorder(new EmptyBorder(5, 0, 5, 0));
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
}