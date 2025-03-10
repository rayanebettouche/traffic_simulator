package view;

import java.awt.Color;
import java.awt.Graphics;

import javax.swing.JPanel;

import model.Intersection;

public class IntersectionView extends JPanel {
    Intersection intersection;

    public IntersectionView(Intersection intersection) {
        this.intersection = intersection;
    }

    public Intersection getIntersection() {
        return intersection;
    }

    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);
        if (!intersection.isSelected()){
            gc.setColor(Color.GRAY);
        }
        else{
            gc.setColor(Color.RED);
        }
        gc.drawRect((int) intersection.getX(), (int) intersection.getY(), 150, 150);

    }

    

}
