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
        setBorder(BorderFactory.createLineBorder(Color.black, 5));
        setBounds((int) intersection.getX(), (int) intersection.getY(), intersection.getWidth(),
                intersection.getHeight());
        //add(new JLabel(intersection.getId()+""));
        //add(new JLabel("x:"+intersection.getX()));
        //add(new JLabel("y:"+intersection.getY()));
       // add(new JLabel("h:"+intersection.getHeight()));
        //add(new JLabel("w:"+intersection.getWidth()));


    }

    public Intersection getIntersection() {
        return intersection;
    }

    public void update_size(double scale) {
        setBounds((int) (intersection.getX() * scale), (int) (intersection.getY() * scale),
                (int) (intersection.getWidth() * scale),
                (int) (intersection.getHeight() * scale));
        revalidate();
        repaint();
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
