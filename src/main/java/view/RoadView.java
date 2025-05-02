package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.util.ArrayList;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import java.awt.event.MouseEvent;

import controller.Selector.SELECTABLE;
import controller.SelectorEditor;
import model.CityMap;
import model.Lane;
import model.Road;

public class RoadView extends JPanel {
    private Road road;
    private SelectorEditor selectorEditor;

    public RoadView(Road road, CityMap cityMap) {
        setLayout(null);
        this.road = road;
        this.selectorEditor = SelectorEditor.getInstance();
		System.out.println("RooadView ->");
		System.out.println( "x: " + road.getStartIntersection().getX() + "  - y: " + road.getStartIntersection().getY());
		System.out.println("lenght: " + road.getLength() + " -- width: " + road.getWidth());
        if (road.isHorizontal()) {
            int x = (int) Math.min(road.getStartIntersection().getX(), road.getEndIntersection().getX());
            setBounds(x - 1000, (int) road.getStartIntersection().getY(),
                    (int) road.getLength(), (int) road.getWidth());

        }
        if (road.isVertical()) {
            int y = (int) Math.min(road.getStartIntersection().getY(), road.getEndIntersection().getY());
            setBounds((int) road.getEndIntersection().getX(), y,
                    (int) road.getWidth(), (int) road.getLength());

        }
        Random rand = new Random();
        setBorder(
                BorderFactory.createLineBorder(new Color(rand.nextInt(255), rand.nextInt(255), rand.nextInt(255)),
                        5));
         addLanes();
       //add(new JLabel(
	   
         //       "start :" + road.getStartIntersection().getId() + "\n end " + road.getEndIntersection().getId()));
        //add(new JLabel("Len:" + road.getLength()));
        setBorder(BorderFactory.createLineBorder(new Color(rand.nextInt(255), rand.nextInt(255), rand.nextInt(255)), 5));
        addLanes();
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectorEditor.handleSelectable(road, SELECTABLE.ROAD);
                System.out.println("Road selected: " + road.getId());
                repaint();
            }
        });
        repaint();
    }

    private void addLanes() {
        for (int i = 0; i < road.getLanes().size(); i++) {
            Lane lane = road.getLanes().get(i);
            if (road.isVertical()) {
                add(new LaneView(lane, Lane.getLANE_WIDTH() * i, 0));
            } else {
                add(new LaneView(lane, 0, Lane.getLANE_WIDTH() * i));
            }
        }
    }

    public void update_size(double scale) {

        if (road.isHorizontal()) {
            if (road.getStartIntersection().getX() < road.getEndIntersection().getX()) {
                setBounds((int) ((road.getStartIntersection().getX() + road.getStartIntersection().getWidth()) * scale),
                        (int) (road.getStartIntersection().getY() * scale), (int) (road.getLength() * scale),
                        (int) (road.getWidth() * scale));

            }else{
                setBounds((int) ((road.getEndIntersection().getX() + road.getEndIntersection().getWidth()) * scale),
                        (int) (road.getStartIntersection().getY() * scale), (int) (road.getLength() * scale),
                        (int) (road.getWidth() * scale)); 
            }
        }
        if (road.isVertical()) {
            if(road.getStartIntersection().getY()<road.getEndIntersection().getY()){
            setBounds((int) (road.getStartIntersection().getX() * scale),
                    (int) ((road.getStartIntersection().getY() + road.getStartIntersection().getHeight()) * scale),
                    (int) (road.getWidth() * scale), (int) (road.getLength() * scale));
        }else{
            setBounds((int) (road.getStartIntersection().getX() * scale),
                    (int) ((road.getEndIntersection().getY() + road.getEndIntersection().getHeight()) * scale),
                    (int) (road.getWidth() * scale), (int) (road.getLength() * scale));
        }
    }

        for (Component cmp : getComponents()) {
            if (cmp instanceof LaneView) {
                LaneView laneView = (LaneView) cmp;
                laneView.update_size(scale);
            }

        }
        revalidate();
        repaint();
    }

    public Road getRoad() {
        return road;
    }

    public void setRaod(Road road) {
        this.road = road;
    }

    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);
    }

}
