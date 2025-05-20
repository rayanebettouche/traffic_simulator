package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Rectangle;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * {@code MainPanel} is a composite Swing panel that integrates a {@link MapPanel} and a {@link StatisticsPanel}
 * <p>
 * It handles UI layout, borders, and periodic updates of traffic-related statistics
 * </p>
 */
public class MainPanel extends JPanel {
    /** Panel displaying live traffic and system statistics */
    StatisticsPanel statistics;

    /** Panel responsible for rendering the interactive city map */
    MapPanel map;

    /** Static reference to the map width */
    static double mapWidth;

    /**
     * Constructs the main panel with the given statistics and map panels
     * <p>
     * This constructor sets up links between the map and statistics panels,
     * configures layout and borders, and starts a timer to update traffic statistics every second
     * </p>
     *
     * @param statistics the panel displaying traffic and system statistics
     * @param map the panel displaying the city map
     */
    public MainPanel(StatisticsPanel statistics, MapPanel map) {
        this.statistics = statistics;
        this.map = map;
        map.setStatisticsPanel(statistics);

        // Schedule layout and UI setup on the EDT after the component is added to the window hierarchy
        SwingUtilities.invokeLater(() -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            setBounds(new Rectangle(window.getSize()));
            setLayout(new BorderLayout());
            JScrollPane mapscroll = new JScrollPane(map);
            add(mapscroll, BorderLayout.CENTER);
            add(statistics.getScrollPane(), BorderLayout.EAST);

            // Set borders for visual clarity
            map.setBorder(BorderFactory.createLineBorder(Color.GREEN));
            setBorder(BorderFactory.createLineBorder(Color.RED));
            statistics.setBorder(BorderFactory.createLineBorder(Color.BLACK));

            // Timer to update traffic vehicle statistics every 1000 milliseconds (1 second)
            Timer trafficTimer = new Timer(1000, e -> {
                int vehicleCount = statistics.getStatistics().getTotalVehicles();
                statistics.getStatistics().trafficVehicleData(vehicleCount);
                statistics.updateStatistics();
            });
            trafficTimer.start();
        });
    }

}
