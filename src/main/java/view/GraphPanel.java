package view;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * A JPanel that draws a graph based on a list of integer data points
 * Used to visualize traffic statistics over time
 */
public class GraphPanel extends JPanel {
    private List<Integer> data; // List of data points

    /**
     * Constructs a GraphPanel with the provided data points
     *
     * @param data the list of integers representing the graph values
     */
    public GraphPanel(List<Integer> data) {
        this.data = data;
        setPreferredSize(new Dimension(400, 300));
        setBackground(Color.WHITE);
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

        Graphics2D g2 = (Graphics2D) g;
        int w = getWidth();
        int h = getHeight();
        int margin = 40;

        int maxVal = data.stream().max(Integer::compareTo).orElse(1);
        int stepX = (w - 2 * margin) / Math.max(data.size() - 1, 1);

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
        for (int i = 0; i < data.size(); i++) {
            int x = margin + i * stepX;
            g2.drawLine(x, h - margin, x, h - margin + 5); // small vertical ticks
            g2.drawString(String.valueOf(i), x - 5, h - margin + 20);
        }

        // Draw ticks on Y-axis
        int numYTicks = 5;
        for (int i = 0; i <= numYTicks; i++) {
            int y = margin + i * (h - 2 * margin) / numYTicks;
            int value = maxVal - i * maxVal / numYTicks;
            g2.drawLine(margin - 5, y, margin, y); // small horizontal ticks
            g2.drawString(String.valueOf(value), 5, y + 5);
        }     

        // Draw the line graph
        g2.setColor(Color.BLUE);
        for (int i = 0; i < data.size() - 1; i++) {
            int x1 = margin + i * stepX;
            int y1 = h - margin - (data.get(i) * (h - 2 * margin) / maxVal);
            int x2 = margin + (i + 1) * stepX;
            int y2 = h - margin - (data.get(i + 1) * (h - 2 * margin) / maxVal);
            g2.drawLine(x1, y1, x2, y2);

            // Draw points
            g2.fillOval(x1 - 3, y1 - 3, 6, 6);
            g2.fillOval(x2 - 3, y2 - 3, 6, 6);
        }
    }
}
