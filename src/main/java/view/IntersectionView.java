package view;

import java.awt.Color;
import java.awt.Graphics;

import javax.swing.JPanel;

import model.Intersection;

public class IntersectionView extends JPanel {
    Intersection intersection;

    public IntersectionView(Intersection intersection) {
        this.intersection = intersection;
        setBackground(Color.DARK_GRAY);

    }

    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);

    }

}
