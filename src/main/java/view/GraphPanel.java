package view;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class GraphPanel extends JPanel {
    private List<Integer> data;

    public GraphPanel(List<Integer> data) {
        this.data = data;
        setPreferredSize(new Dimension(400, 300));
        setBackground(Color.WHITE);
    }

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

        g2.setColor(Color.GRAY);
        g2.drawLine(margin, h - margin, w - margin, h - margin); 
        g2.drawLine(margin, margin, margin, h - margin);        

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
