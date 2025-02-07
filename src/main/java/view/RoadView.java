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
        setPreferredSize(new Dimension(road.getNumLanes() * road.LANE_WIDTH, (int) road.getLength()));
        setBackground(Color.GRAY);
    }

    public Road getRaod() {
        return road;
    }

    public void setRaod(Road road) {
        this.road = road;
    }

    @Override
    protected void paintComponent(Graphics gc){
        super.paintComponent(gc);
        
       
        
    }
}
