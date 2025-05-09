package view;

import javax.swing.*;

import model.Statistics;

import java.awt.*;
import java.util.List;
import java.util.Random;

/**
 * A JPanel that draws a graph based on a list of integer data points
 * Used to visualize traffic statistics over time
 */
public class GraphPanel extends JPanel {
    private List<Integer> data; // List of data points
    private int totalPointsAdded = 0;
    private Timer updateTimer;
    private Statistics statistics;

    /**
     * Constructs a GraphPanel with the provided data points
     *
     * @param data the list of integers representing the graph values
     */
    public GraphPanel(Statistics statistics, List<Integer> data) {
        this.data = data;
        this.statistics = statistics;
        setPreferredSize(new Dimension(400, 300));
        setBackground(Color.WHITE);
        startAutoUpdate(); // starts dynamic update
    }

    /**
     * Paints the graph on the panel
     *
     * @param g the Graphics object used for drawing
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data == null || data.isEmpty()) return;

        List<Integer> visibleData = data.size() > 20
            ? data.subList(data.size() - 20, data.size())
            : data;

        Graphics2D g2 = (Graphics2D) g;
        int w = getWidth();
        int h = getHeight();
        int margin = 40;

        int maxVal = visibleData.stream().max(Integer::compareTo).orElse(1);
        int stepX = (w - 2 * margin) / Math.max(visibleData.size() - 1, 1);

        // Draw X and Y axis
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(margin, h - margin, w - margin, h - margin); // X-axis
        g2.drawLine(margin, margin, margin, h - margin);         // Y-axis

        // Draw axis labels
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        g2.drawString("Time", w / 2, h - 10);
        g2.drawString("Vehicles", 5, h / 2);

        // Draw ticks on X-axis
        g2.setFont(new Font("Arial", Font.PLAIN, 10));
        int startSecond = Math.max(totalPointsAdded - visibleData.size() + 1, 1);
        for (int i = 0; i < visibleData.size(); i++) {
            int x = margin + i * stepX;
            g2.drawLine(x, h - margin, x, h - margin + 5);
            g2.drawString(String.valueOf(startSecond + i), x - 5, h - margin + 20);
        }
        // Draw ticks on Y-axis
        int numYTicks = 5;
        for (int i = 0; i <= numYTicks; i++) {
            int y = margin + i * (h - 2 * margin) / numYTicks;
            int value = maxVal - i * maxVal / numYTicks;
            g2.drawLine(margin - 5, y, margin, y); // small horizontal ticks
            g2.drawString(String.valueOf(value), 5, y + 5);
        }     

        // Draw the line graph with points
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
     * Adds a new data point to the graph
     * If there are more than 20 values, removes the oldest
     *
     * @param value the new integer value to add
     */
    public void addDataPoint(int value) {
        data.add(value);
        totalPointsAdded++;
        if (data.size() > 20) {
            data.remove(0); // remove the oldest value
        }
        repaint(); // redraw the graph with updated data
    }

    /**
     * Starts a timer that adds a new random data point every second
     */
    private void startAutoUpdate() {
        updateTimer = new Timer(1000, e -> {
            int newValue = statistics.getTotalVehicles();
            addDataPoint(newValue);
        });
        updateTimer.start();
    }

    public void stopAutoUpdate() {
        if (updateTimer != null && updateTimer.isRunning()) {
            updateTimer.stop();
        }
    }
}
