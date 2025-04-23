package view;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale.LanguageRange;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import controller.SelectorEditor;
import model.Buildings;
import model.CityMap;
import model.Intersection;
import model.Lane;
import model.Road;
import model.TrafficLight;
import utils.Direction;

public class MapPanel extends JPanel {
    private CityMap map;
    private SelectorEditor selectorEditor;
    private double zoom_factor = 1.0;
    int counter = 0;
    final double scale = 0.9;
    private Timer timer;

    public MapPanel() {
        super();
        setLayout(null);
        this.selectorEditor = SelectorEditor.getInstance();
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
            intersectionView.addMouseListener(selectorEditor.createMouseListener(intersectionView));
            intersectionView.setBounds((int) intersection.getX(), (int) intersection.getY(), intersection.getWidth(),
                    intersection.getHeight());
            add(intersectionView);

        }
        for (Road road : map.getRoads()) {
            RoadView roadView = new RoadView(road, map);
            roadView.addMouseListener(selectorEditor.createMouseListener(roadView));
            add(roadView);

            // add trafficlight view
            if(road.hasTrafficLight()){
                TrafficLight trafficLight = road.getTrafficLight();
                TrafficLightView trafficLightView = new TrafficLightView(trafficLight);

                Intersection end = road.getEndIntersection();
                int width = 60;
                int height = 180;
                //get the x y from the end and creat the trafficlight
                int x = end.getX();
                int y = end.getY();

                if (road.getDirection() == Direction.NORTH){
                    x += end.getWidth();
                    y += (end.getHeight() - height) / 2;
                }else if(road.getDirection() == Direction.SOUTH){
                    x += end.getWidth();
                    y += (end.getHeight() + height) / 2;
                }else if(road.getDirection() == Direction.EAST) {
                    x += (end.getWidth() + width) / 2;
                    y += end.getHeight();
                }else {
                    x += (end.getWidth() - width) / 2;
                    y += end.getHeight();
                }
                trafficLightView.setBounds(x,y,width,height);
                add(trafficLightView);
            }
        }
        for (Buildings buildings : map.getBuildings()) {
            BuildingView buildingView = new BuildingView(buildings, map);
            buildingView.addMouseListener(selectorEditor.createMouseListener(buildingView));
            add(buildingView);
        }

    }

    public void zoom_In() {
        if (zoom_factor < 2) {
            zoom_factor += 0.5;
            update_Model(1 / scale);
        }

    }

    public void zoom_Out() {
        if (zoom_factor > 0.3) {

            zoom_factor -= 0.5;
            update_Model(scale);
        }

    }

    void update_Model(double scale) {
        if (map == null)
            return;
        for (Intersection intersection : map.getIntersections()) {
            intersection.setX((int) (intersection.getX() * scale));
            intersection.setY((int) (intersection.getY() * scale));
        }
        for (Buildings buildings : map.getBuildings()) {
            buildings.setWidth((int) (buildings.getWidth() * scale));
            buildings.setLength((int) (buildings.getLength() * scale));
        }
        for (Road road : map.getRoads()) {
            road.setLength(road.getLength() * scale);
            for (Lane lane : road.getLanes()) {
                lane.setLength((int) (lane.getLength() * scale));
            }
        }
        Lane.LANE_WIDTH *= scale;
        update_View(scale);
    }

    void update_View(double scale) {
        for (Component cmp : getComponents()) {
            if (!(cmp instanceof JLabel)) {
                if (cmp instanceof RoadView) {
                    RoadView view = (RoadView) cmp;
                    view.update_size(scale);
                }
                cmp.setBounds((int) (cmp.getX() * scale), (int) (cmp.getY() * scale),
                        (int) (cmp.getWidth() * scale),
                        (int) (cmp.getHeight() * scale));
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
