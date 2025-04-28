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
        g2.setColor(Color.BLUE);
        g2.setStroke(new BasicStroke(2));

        int w = getWidth(), h = getHeight(), margin = 40;
        int maxVal = data.stream().max(Integer::compareTo).orElse(1);
        int stepX = (w - 2 * margin) / Math.max(data.size() - 1, 1);

        // Draw X and Y axes
        g2.setColor(Color.GRAY);
        g2.drawLine(margin, h - margin, w - margin, h - margin); // X-axis
        g2.drawLine(margin, margin, margin, h - margin);        // Y-axis

        // Draw the line graph
        g2.setColor(Color.BLUE);
        for (int i = 0; i < data.size() - 1; i++) {
            int x1 = margin + i * stepX;
            int y1 = h - margin - (data.get(i) * (h - 2 * margin) / maxVal);
            int x2 = margin + (i + 1) * stepX;
            int y2 = h - margin - (data.get(i + 1) * (h - 2 * margin) / maxVal);
            g2.drawLine(x1, y1, x2, y2);
        }
    }
}
