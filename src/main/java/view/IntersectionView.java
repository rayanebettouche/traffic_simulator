package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.LayoutManager;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;

import model.Intersection;

public class IntersectionView extends JPanel {
    Intersection intersection;

    public IntersectionView(Intersection intersection) {
        setLayout(new BorderLayout());
        this.intersection = intersection;
        setBackground(Color.DARK_GRAY);
        setBorder(BorderFactory.createLineBorder(Color.black));
        setBounds((int) intersection.getX(), (int) intersection.getY(), intersection.getWidth(),
                intersection.getHeight());

    }

    public Intersection getIntersection() {
        return intersection;
    }

    public void update_size(double scale) {
        setBounds((int) (intersection.getX() * scale), (int) (intersection.getY() * scale),
                (int) (intersection.getWidth() * scale),
                (int) (intersection.getHeight() * scale));
        repaint();
        revalidate();
    }

    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);
        if (!intersection.isSelected()) {
            gc.setColor(Color.GRAY);
        } else {
            gc.setColor(Color.RED);
        }
        // gc.drawRect((int) (intersection.getX() * scale), (int) (intersection.getY() *
        // scale), (int) (150 * scale), (int)(150 * scale));

    }

}
