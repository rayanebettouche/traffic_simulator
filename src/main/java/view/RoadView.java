package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import model.Road;

public class RoadView extends JPanel {
    private Road road;

    public RoadView(Road road) {
        this.road = road;
        setSize(new Dimension(road.getNumLanes() * road.LANE_WIDTH, (int) road.getLength()));
        System.out.println("je suis dans le constructeur de raodview");
        setBackground(Color.GRAY);
        repaint();
    }

    public Road getRaod() {
        return road;
    }

    public void setRaod(Road road) {
        this.road = road;
    }

    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);

        for (int i = 1; i <= road.getNumLanes(); i++) {
            if (road.isVertical) {
                gc.drawLine(0, i * road.getLANE_WIDTH(), 0, i * road.getLANE_WIDTH());
                System.out.println("je suis dans la methode paintcomponenet de mapview");
            } else {
                gc.drawLine(i * road.getLANE_WIDTH(), 0, i * road.getLANE_WIDTH(), 0);
            }
        }

    }
}
