package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import model.Road;
import model.Vehicules.Vehicles;

public class RoadView extends JPanel {
    private Road road;
    

    public RoadView(Road road) {
        this.road = road;
        setSize(new Dimension(road.getNumLanes() * Road.LANE_WIDTH, (int) road.getLength()));
        if (road.isHorizontal()) {
            setBounds((int) (road.getStartIntersection().getX() + road.getStartIntersection().getWidth()),
                    (int) road.getStartIntersection().getY(), (int) road.getLength(), (int) road.getWidth());

        }
        if (road.isVertical()) {
            setBounds((int) road.getStartIntersection().getX(),
                    (int) (road.getStartIntersection().getY() + road.getStartIntersection().getHeight()),
                    (int) road.getWidth(), (int) road.getLength());

        }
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
        gc.setColor(Color.WHITE);
        for (int i = 1; i <= road.getNumLanes(); i++) {
            if (road.isVertical()) {
                gc.drawLine(road.getLANE_WIDTH(), 0, road.getLANE_WIDTH(), (int) road.getLength());
            } else {
                gc.drawLine(0, i * road.getLANE_WIDTH(), (int) road.getLength(), i * road.getLANE_WIDTH());
            }
        }

    }
}
