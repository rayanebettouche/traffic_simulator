package view;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import model.CityMap;
import model.Intersection;
import model.Residences;
import model.Road;
import model.TrafficLight;
import utils.Direction;

public class MapPanel extends JPanel {
    private CityMap map;
    private double zoom_factor = 1.0;
    int counter = 0;
    final double scale = 1.2;
    private Timer timer;

    public MapPanel() {
        super();
        setLayout(null);
        setPreferredSize(new Dimension(3000, 3000));
        try {
            addComponentListener(new ComponentAdapter() {

                @Override
                public void componentResized(ComponentEvent e) {

                    if (map == null) {
                        map = new CityMap(2 * getWidth(), 2 * getHeight());// initilizes the city
                    }
                    add_labels();
                    drawMap();
                    loop();
                    revalidate();
                    repaint();
                }
            });

        } catch (

        Exception e) {
            e.printStackTrace();
        }
    }

    public void drawMap() {
        for (Component cmp : this.getComponents()) {
            if (!(cmp instanceof JLabel))
                remove(cmp);
        }
        for (Intersection intersection : map.getIntersections()) {
            IntersectionView intersectionView = new IntersectionView(intersection);
            add(intersectionView);

        }
        for (Road road : map.getRoads()) {
            RoadView roadView = new RoadView(road, map);
            add(roadView);

            // add trafficlight view
            if(road.hasTrafficLight()){
                TrafficLight endTL = road.getendTrafficLight();
                if (endTL != null) {
                    int numLights = endTL.getLights().size();
                    TrafficLightView endTLView = new TrafficLightView(endTL);
                    int tlWidth = 15*numLights;
                    int tlHeight = 10;
                    int x, y;
                    Intersection end = road.getEndIntersection();
                    if (road.isHorizontal()) {
                        x = end.getX() + end.getWidth();
                        y = end.getY() + (end.getHeight() - tlHeight) / 2;

                    } else { // vertical
                        x = end.getX() + (end.getWidth() - tlWidth) / 2;
                        y = end.getY() + end.getHeight();
                    }
                    endTLView.setBounds(x, y, tlWidth, tlHeight);
                    add(endTLView);
                    setComponentZOrder(endTLView, 0);
                }
                TrafficLight startTL = road.getStartTrafficLight();
                if (startTL != null) {
                    int numLights = startTL.getLights().size();
                    TrafficLightView startTLView = new TrafficLightView(startTL);
                    int tlWidth = 15 * numLights;
                    int tlHeight = 10;
                    int x, y;
                    Intersection start = road.getStartIntersection();
                    if (road.isHorizontal()) {
                        x = start.getX() - tlWidth;
                        y = start.getY() + (start.getHeight() - tlHeight) / 2;

                    } else { // vertical
                        x = start.getX() + (start.getWidth() - tlWidth) / 2;
                        y = start.getY() - tlHeight;

                    }
                    startTLView.setBounds(x, y, tlWidth, tlHeight);
                    add(startTLView);
                    setComponentZOrder(startTLView, 0);
                }

            }
        }
        for (Residences residences : map.getResidences()) {
            ResidenceView residenceView = new ResidenceView(residences);
            add(residenceView);
        }

    }

    public void zoom_In() {
        if (zoom_factor < 2) {
            zoom_factor *= scale;
            update_zoom(zoom_factor);
        }

    }

    public void zoom_Out() {
        if (zoom_factor > 0.3) {
            zoom_factor /= scale;
            update_zoom(zoom_factor);
        }

    }

    void update_zoom(double zoom_factor) {
        for (Component cmp : getComponents()) {
            if (!(cmp instanceof JLabel)) {
                if (cmp instanceof RoadView) {
                    RoadView view = (RoadView) cmp;
                    view.update_size(zoom_factor);
                }
                if (cmp instanceof ResidenceView) {
                    ResidenceView view = (ResidenceView) cmp;
                    view.update_size(zoom_factor);
                }
                if (cmp instanceof IntersectionView) {
                    IntersectionView view = (IntersectionView) cmp;
                    view.update_size(zoom_factor);

                }
            }
        }
    }

    /*
     * void update_Model(double scal) {
     * if (map == null)
     * return;
     * 
     * for (Intersection intersection : map.getIntersections()) {
     * intersection.setX((int) Math.round(intersection.getX() * scal));
     * intersection.setY((int) Math.round(intersection.getY() * scal));
     * }
     * 
     * for (Buildings buildings : map.getBuildings()) {
     * buildings.setWidth((int) Math.round(buildings.getWidth() * scal));
     * buildings.setLength((int) Math.round(buildings.getLength() * scal));
     * }
     * 
     * for (Road road : map.getRoads()) {
     * road.setLength(Math.round(road.getLength() * scal));
     * for (Lane lane : road.getLanes()) {
     * lane.setLength((int) Math.round(lane.getLength() * scal));
     * }
     * }
     * for (Vehicles vehicles : map.getVehicles()) {
     * vehicles.setLength(vehicles.getLength() * scal);
     * vehicles.setWidth(vehicles.getWidth() * scal);
     * }
     * Lane.LANE_WIDTH = (int) Math.round(Lane.LANE_WIDTH * scal);
     * update_View(scal);
     * }
     */

    void update_View(double scal) {
        for (Component cmp : getComponents()) {
            if (!(cmp instanceof JLabel)) {
                if (cmp instanceof RoadView) {
                    RoadView view = (RoadView) cmp;
                    view.update_size(scal);
                }
                cmp.setBounds(
                        (int) Math.round(cmp.getX() * scal),
                        (int) Math.round(cmp.getY() * scal),
                        (int) Math.round(cmp.getWidth() * scal),
                        (int) Math.round(cmp.getHeight() * scal));
            }
        }
    }

    void loop() {
        if (timer == null)
            timer = new Timer(100, e -> {
                repaint();
            });
        timer.start();
    }

    void add_labels() {
        JLabel minus = new JLabel(
                new ImageIcon((new ImageIcon(getClass().getResource("/minus.png")).getImage()
                        .getScaledInstance(30, 30, Image.SCALE_SMOOTH))));
        JLabel plus = new JLabel(
                new ImageIcon((new ImageIcon(getClass().getResource("/plus.png")).getImage()
                        .getScaledInstance(30, 30, Image.SCALE_SMOOTH))));

        minus.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {

                zoom_Out();

            }
        });
        plus.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                zoom_In();

            }
        });
        plus.setBounds(30, 20, 30, 30);
        minus.setBounds(60, 20, 30, 30);

        add(plus);
        add(minus);

    }

    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);

    }
}
