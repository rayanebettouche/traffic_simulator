package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import model.Road;
import model.Selectable;

public class RoadView extends JPanel{
    private Road road;

    public RoadView(Road road) {
        this.road = road;
        setPreferredSize(new Dimension(road.getNumLanes() * road.LANE_WIDTH, (int) road.getLength()));
    }

    public Road getRoad() {
        return road;
    }

    public void setRaod(Road road) {
        this.road = road;
    }

    @Override
    protected void paintComponent(Graphics gc){
        super.paintComponent(gc);
        
        if (!road.isSelected()){
            gc.setColor(Color.WHITE);
        }
        else{
            gc.setColor(Color.RED);
        }

        for (int i = 1; i <= road.getNumLanes(); i++) {
            if (road.isVertical()) {
                gc.drawLine(road.getLANE_WIDTH(), 0, road.getLANE_WIDTH(), (int) road.getLength());
            } else {
                gc.drawLine(0, i * road.getLANE_WIDTH(), (int) road.getLength(), i * road.getLANE_WIDTH());
            }
        }
    }

}
