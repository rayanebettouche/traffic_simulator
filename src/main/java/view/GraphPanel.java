package view;

import javax.swing.*;

import model.CityMap;
import model.Statistics;

import java.awt.*;
import java.util.List;

/**
 * A class that displays a real-time line graph of the number of vehicles over time
 * The graph shows up to the last 20 data points, updating automatically every second
 */
public class GraphPanel extends JPanel {
    /** List traffic data points over time */
    private List<Integer> data;

    /** Total number of data points added since the panel was created */
    private int totalPointsAdded = 0;

    /** Timer that triggers periodic updates to the graph data */
    private Timer updateTimer;

    /** Reference to the Statistics model, used to update and retrieve traffic dat. */
    private Statistics statistics;

    /** Reference to the CityMap model, used to get the current number of vehicles */
    private CityMap cityMap;

    /**
     * Constructs a GraphPanel with references to Statistics and CityMap
     * Initializes the data list from the statistics history and starts the update timer
     *
     * @param statistics the Statistics object managing traffic data history
     * @param cityMap the CityMap object providing current vehicle count
     */
    public GraphPanel(Statistics statistics, CityMap cityMap) {
        this.statistics = statistics;
        this.cityMap = cityMap;
        this.data = statistics.getTrafficOverTime(); // initialize with historical data
        setPreferredSize(new Dimension(400, 300));
        setBackground(Color.WHITE);
        startAutoUpdate();
    }

    /**
     * Paints the line graph representing vehicle counts over time
     * Displays up to the last 20 points, with labeled axes and data points
     *
     * @param g the Graphics object used for drawing
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data == null || data.isEmpty()) return;

        // Show last 20 data points if more than 20 exist
        List<Integer> visibleData = data.size() > 20
            ? data.subList(data.size() - 20, data.size())
            : data;

        Graphics2D g2 = (Graphics2D) g;
        int w = getWidth();
        int h = getHeight();
        int margin = 40;

        int maxVal = visibleData.stream().max(Integer::compareTo).orElse(1);
        int stepX = (w - 2 * margin) / Math.max(visibleData.size() - 1, 1);

        // Draw axes
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(margin, h - margin, w - margin, h - margin); // X-axis
        g2.drawLine(margin, margin, margin, h - margin);         // Y-axis

        // Axis labels
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        g2.drawString("Time", w / 2, h - 10);
        g2.drawString("Vehicles", 5, h / 2);

        // Draw time tick marks and labels on X-axis
        g2.setFont(new Font("Arial", Font.PLAIN, 10));
        int startSecond = Math.max(totalPointsAdded - visibleData.size() + 1, 1);
        for (int i = 0; i < visibleData.size(); i++) {
            int x = margin + i * stepX;
            g2.drawLine(x, h - margin, x, h - margin + 5);
            g2.drawString(String.valueOf(startSecond + i), x - 5, h - margin + 20);
        }

        // Draw Y-axis tick marks and labels
        int numYTicks = 5;
        for (int i = 0; i <= numYTicks; i++) {
            int y = margin + i * (h - 2 * margin) / numYTicks;
            int value = maxVal - i * maxVal / numYTicks;
            g2.drawLine(margin - 5, y, margin, y);
            g2.drawString(String.valueOf(value), 5, y + 5);
        }

        // Draw the line graph and points
        g2.setColor(Color.BLUE);
        for (int i = 0; i < visibleData.size() - 1; i++) {
            int x1 = margin + i * stepX;
            int y1 = h - margin - (visibleData.get(i) * (h - 2 * margin) / maxVal);
            int x2 = margin + (i + 1) * stepX;
            int y2 = h - margin - (visibleData.get(i + 1) * (h - 2 * margin) / maxVal);
            g2.drawLine(x1, y1, x2, y2);

            g2.fillOval(x1 - 3, y1 - 3, 6, 6);
            g2.fillOval(x2 - 3, y2 - 3, 6, 6);
        }
    }

    /**
     * Adds a new data point representing the current vehicle count
     * Updates the Statistics object and repaints the graph
     * Keeps only the last 20 data points for display
     *
     * @param value the vehicle count to add as a data point
     */
    public void addDataPoint(int value) {
        statistics.trafficVehicleData(value);
        data.add(value);
        totalPointsAdded++;
        if (data.size() > 20) {
            data.remove(0);
        }
        repaint();
    }

    /**
     * Starts a timer to update the graph every second with the current number of vehicles in the CityMap
     */
    private void startAutoUpdate() {
        updateTimer = new Timer(1000, e -> {
            int currentVehicleCount = cityMap.getVehicles().size(); // actual vehicle count
            System.out.println("Current vehicles in CityMap: " + currentVehicleCount);
            addDataPoint(currentVehicleCount);
        });
        updateTimer.start();
    }

    /**
     * Stops the automatic update timer if it is running
     */
    public void stopAutoUpdate() {
        if (updateTimer != null && updateTimer.isRunning()) {
            updateTimer.stop();
        }
    }
}
