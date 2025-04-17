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
        if (road.isHorizontal()) {
            setBounds((int) road.getStartIntersection().getX(), (int) road.getStartIntersection().getY(),
                    (int) road.getLength(), (int) road.getWidth());
        }
        if (road.isVertical()) {
            setBounds((int) road.getStartIntersection().getX(),
                    (int) road.getStartIntersection().getY(),
                    (int) road.getWidth(), (int) road.getLength());

        }
        Random rand = new Random();
        setBorder(BorderFactory.createLineBorder(new Color(rand.nextInt(255), rand.nextInt(255), rand.nextInt(255)), 5));
        addLanes();
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                System.out.println("Mouse clicked on road: " + road.getId());
                if (selectorEditor.getEditorMode() == true){
                    System.out.println("Road selected: " + road.getId());
                    System.out.println(selectorEditor.isSelected());
                    repaint();
                }
            }
        });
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
            setBounds((int) ((road.getStartIntersection().getX() + road.getStartIntersection().getWidth()) * scale),
                    (int) (road.getStartIntersection().getY() * scale), (int) (road.getLength() * scale),
                    (int) (road.getWidth() * scale));

        }
        if (road.isVertical()) {
            setBounds((int) (road.getStartIntersection().getX() * scale),
                    (int) ((road.getStartIntersection().getY() + road.getStartIntersection().getHeight()) * scale),
                    (int) (road.getWidth() * scale), (int) (road.getLength() * scale));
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

    public void removeView() {
    getParent().remove(this);  // Supprime du conteneur parent
    getParent().revalidate();
    getParent().repaint();
    }

}
