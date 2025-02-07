package view;

import java.awt.Graphics;
import java.awt.Window;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import model.CityMap;
import model.Intersection;
import model.Road;

public class MapPanel extends JPanel {
    private CityMap map;

    public MapPanel() {
        super();
        JScrollPane scrollPane = new JScrollPane(this);
        //this.add(scrollPane);
    }

    public MapPanel(CityMap map) {
        this();
        this.map = map;
    }

    /*
     * public void drawMap() {
     * for (Intersection intersection : map.getIntersections())
     * add(new IntersectionView(intersection));
     * for (Road road : map.getRoads())
     * add(new RoadView(road));
     * 
     * }
     */

    @Override
    protected void paintComponent(Graphics gc) {

    }

}
