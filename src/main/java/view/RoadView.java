package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.util.ArrayList;
import java.util.Random;

import javax.swing.JPanel;

import java.awt.event.MouseEvent;

import controller.Selector.SELECTABLE;
import controller.SelectorEditor;
import model.CityMap;
import model.Lane;
import model.Road;
import model.Selectable;

public class RoadView extends JPanel{
    private Road road;
    private SelectorEditor selectorEditor;

    public RoadView(Road road, CityMap cityMap) {
        setLayout(null);
        this.road = road;
        this.selectorEditor = SelectorEditor.getInstance();
        setSize(new Dimension(road.getNumLanes() * Lane.getLANE_WIDTH(), (int) road.getLength()));
        Random random = new Random();
        setBackground(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
        if (road.isHorizontal()) {
            setBounds((int) (road.getStartIntersection().getX() + road.getStartIntersection().getWidth()),
                    (int) road.getStartIntersection().getY(), (int) road.getLength(), (int) road.getWidth());

        }
        if (road.isVertical()) {
            setBounds((int) road.getStartIntersection().getX(),
                    (int) (road.getStartIntersection().getY() + road.getStartIntersection().getHeight()),
                    (int) road.getWidth(), (int) road.getLength());

        }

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

    void update_size(double scale) {
        for (Component cmp : getComponents()) {
            cmp.setBounds((int) (cmp.getX() * scale), (int) (cmp.getY() * scale), (int) (getWidth() * scale),
                    (int) (getHeight() * scale));
        }
        repaint();
        revalidate();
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
        
        if (!road.isSelected()){
            gc.setColor(Color.WHITE);
        }
        else{
            gc.setColor(Color.RED);
        }

        for (int i = 1; i <= road.getNumLanes(); i++) {
            if (road.isVertical()) {
                //gc.drawLine(road.getLANE_WIDTH(), 0, road.getLANE_WIDTH(), (int) road.getLength());
            } else {
                //gc.drawLine(0, i * road.getLANE_WIDTH(), (int) road.getLength(), i * road.getLANE_WIDTH());
            }
        }
    }       

    public void removeView() {
    getParent().remove(this);  // Supprime du conteneur parent
    getParent().revalidate();
    getParent().repaint();
    }

}
