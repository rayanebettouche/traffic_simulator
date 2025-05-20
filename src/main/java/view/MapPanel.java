package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.awt.image.ImageObserver;
import java.awt.event.MouseListener;
import java.awt.geom.Area;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import model.Buildings;
import model.CityMap;
import model.Garden;
import model.Intersection;
import model.Lane;
import model.Residences;
import model.Road;
import model.Selectable;
import model.Vehicules.Vehicles;
import utils.ImageManager;
import model.TrafficLight;
import model.TrafficLight.LightState;
import utils.Direction;
import controller.*;

/**
 * The {@code MapPanel} class is a custom Swing {@link JPanel} that displays a
 * dynamic and interactive representation of a {@link CityMap}
 * <p>
 * It supports zooming, clickable elements, traffic light rendering, and updates via a timer loop
 * It also integrates with {@link StatisticsPanel} and uses {@link Selector} for element selection
 * </p>
 */
public class MapPanel extends JPanel {
    private CityMap map;
    private double zoom_factor = 1.0;
    int counter = 0;
    final double scale = 1.2;
    private Timer timer;
    private Selector selector;
    private StatisticsPanel statisticsPanel;


    /**
     * Constructor for MapPanel
     */
    public MapPanel() {
        super();
        setLayout(null);
        //System.out.println("Saving intersections: " + map.getIntersections().size() + " items");
        setPreferredSize(new Dimension(3000, 3000));
        map = new CityMap(3000, 3000); 
        add_labels();
        selector = new Selector(map);
        loop();
        try {
            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {

                    /*map = new CityMap(2 * getWidth(), 2 * getHeight());// initilizes the city
            
                    if (map == null) {
                        map = new CityMap(2 * getWidth(), 2 * getHeight());// initilizes the city
                    }
                    if (MainFrame.sharedEscPanel != null) {
                        MainFrame.sharedEscPanel.setMap(map); // change the map of the escpanel for the save
                    }
                    add_labels();
                    selector = new Selector(map);
                    loop();
                    revalidate();
                    repaint();/* */
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    System.out.println("clique detecte");
                    selector.handleselction(e.getX(), e.getY());
                    List<Selectable> items = selector.getSelectedItems();
                   
                        repaint();

                }
            });

        } catch (

        Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Draws intersections on a given Graphics context using the current zoom factor
     *
     * @param gc the Graphics context to draw on
     * @param map the CityMap to draw
     * @param zoom_factor the current zoom level
     * @param imageObserver the image observer
     */
    public static void drawMap(Graphics gc,CityMap map,double zoom_factor ,ImageObserver imageObserver){
        ImageManager imageManager = ImageManager.getInstance();
        gc.setColor(Color.DARK_GRAY);
        if (map == null)
            return;
        for (Intersection intersection : map.getIntersections()) {
            gc.setColor(Color.DARK_GRAY);
            if (intersection.isSelected()) {
                gc.setColor(Color.GREEN);
            }
            gc.fillRect((int) Math.round(intersection.getX() * zoom_factor),
                    (int) Math.round(intersection.getY() * zoom_factor),
                    (int) Math.round(intersection.getWidth() * zoom_factor),
                    (int) Math.round(intersection.getHeight() * zoom_factor));

        }
        gc.setColor(Color.GRAY);
    }

    /**
     * Zooms in the view by multiplying the zoom factor
     */
    public void zoom_In() {
        if (zoom_factor < 2) {
            zoom_factor *= scale;
            revalidate();
            repaint();
        }

    }

    /**
     * Zooms out the view by dividing the zoom factor
     */
    public void zoom_Out() {
        if (zoom_factor > 0.3) {
            zoom_factor /= scale;
            revalidate();
            repaint();
        }

    }

    /**
     * Starts the repaint loop using a timer
     */
    void loop() {
        if (timer == null)
            timer = new Timer(100, e -> {
                repaint();
            });
        timer.start();
    }

    /**
     * Adds zoom control buttons to the panel
     */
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

    /**
     * Paints the entire city map, including intersections, roads, vehicles, buildings, and traffic lights
     *
     * @param gc the Graphics context
     */
    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);
        ImageManager imageManager = ImageManager.getInstance();
        gc.setColor(Color.DARK_GRAY);
        if (map == null)
            return;
        for (Intersection intersection : map.getIntersections()) {
            if(intersection.isSelected()){
                gc.setColor(Color.GREEN);
            }else{
                gc.setColor(Color.DARK_GRAY);
            }
            gc.fillRect((int) Math.round(intersection.getX() * zoom_factor),
                    (int) Math.round(intersection.getY() * zoom_factor),
                    (int) Math.round(intersection.getWidth() * zoom_factor),
                    (int) Math.round(intersection.getHeight() * zoom_factor));
           
        }
        gc.setColor(Color.GRAY);
        for (Road road : map.getRoads()) {
            if(road.isSelected()){
                gc.setColor(Color.GREEN);
            }
            if (road.isHorizontal()) {

                gc.fillRect((int) Math.round(road.getX() * zoom_factor),
                        (int) Math.round(road.getY() * zoom_factor),
                        (int) Math.round(road.getLength() * zoom_factor),
                        (int) Math.round(road.getWidth() * zoom_factor));

                gc.setColor(Color.WHITE);
                for (int i = 0; i < road.getNumLanes(); i++) {
                    Lane lane = road.getLanes().get(i);

                    gc.drawRect((int) Math.round(road.getX() * zoom_factor),
                            (int) Math.round((road.getY() + Lane.getLANE_WIDTH() * i) * zoom_factor),
                            (int) Math.round(road.getLength() * zoom_factor),
                            (int) Math.round(Lane.getLANE_WIDTH() * zoom_factor));
                    Point point = lane.getCenter(50, 20);
                    gc.drawImage(imageManager.loadImageAsImage(lane.getDirectionpath()),
                            (int) Math.round(point.getX() * zoom_factor),
                            (int) Math.round(point.getY() * zoom_factor), (int) (50 * zoom_factor),
                            (int) (20 * zoom_factor), this);

                    for (Vehicles vehicles : lane.getVehicles()) {
                        gc.drawImage(imageManager.loadImageAsImage(vehicles.getImagePath()),
                                (int) (vehicles.getX() * zoom_factor),
                                (int) (vehicles.getY() * zoom_factor), (int) (vehicles.getLength() * zoom_factor),
                                (int) (vehicles.getWidth() * zoom_factor), this);

                    }
                }
                gc.setColor(Color.GRAY);
            } else {
                gc.fillRect((int) Math.round(road.getX() * zoom_factor),
                        (int) Math.round(road.getY() * zoom_factor),
                        (int) Math.round(road.getWidth() * zoom_factor),
                        (int) Math.round(road.getLength() * zoom_factor));

                gc.setColor(Color.WHITE);
                for (int i = 0; i < road.getNumLanes(); i++) {
                    Lane lane = road.getLanes().get(i);

                    gc.drawRect((int) Math.round((road.getX() + Lane.getLANE_WIDTH() * i) * zoom_factor),
                            (int) Math.round(road.getY() * zoom_factor),
                            (int) Math.round(Lane.getLANE_WIDTH() * zoom_factor),
                            (int) Math.round(road.getLength() * zoom_factor));

                    Point point = lane.getCenter(20, 50);
                    gc.drawImage(imageManager.loadImageAsImage(lane.getDirectionpath()),
                            (int) Math.round(point.getX() * zoom_factor),
                            (int) Math.round(point.getY() * zoom_factor),
                            (int) (20 * zoom_factor), (int) (50 * zoom_factor), this);

                    for (Vehicles vehicles : lane.getVehicles()) {
                        gc.drawImage(imageManager.loadImageAsImage(vehicles.getImagePath()),
                                (int) Math.round(vehicles.getX() * zoom_factor),
                                (int) (vehicles.getY() * zoom_factor), (int) (vehicles.getWidth() * zoom_factor),
                                (int) (vehicles.getLength() * zoom_factor), this);

                    }
                }
                gc.setColor(Color.GRAY);
            }
        }
        gc.setColor(Color.blue);

        for (Residences residences : map.getResidences()) {
            if (residences instanceof Garden) {
                Garden garden = (Garden) residences;
                gc.drawImage(imageManager.loadImageAsImage(garden.getImagePath()),
                        (int) (garden.getX() * zoom_factor), (int) (garden.getY() * zoom_factor),
                        (int) (garden.getWidth() * zoom_factor), (int) (garden.getHeight() * zoom_factor), this);
            } else {
                for (Buildings build : residences.getBuildings()) {
                    gc.drawImage(imageManager.loadImageAsImage(build.getImagePath()),
                            (int) (build.getX() * zoom_factor),
                            (int) (build.getY() * zoom_factor),
                            (int) (build.getWidth() * zoom_factor), (int) (build.getLength() * zoom_factor), this);

                }
            }
        }

        for (Road road : map.getRoads()) {
            if (!road.hasTrafficLight()) continue;
            TrafficLight tl = road.getendTrafficLight();
            TrafficLight tl2 = road.getStartTrafficLight();
            if (tl == null) continue;

            Intersection end = road.getEndIntersection();
            Intersection start = road.getStartIntersection();
            int ix = (int) Math.round(end.getX() * zoom_factor);
            int iy = (int) Math.round(end.getY() * zoom_factor);
            int iw = (int) Math.round(end.getWidth()  * zoom_factor);
            int ih = (int) Math.round(end.getHeight() * zoom_factor);

            int ix2 = (int) Math.round(start.getX()      * zoom_factor);
            int iy2 = (int) Math.round(start.getY()      * zoom_factor);
            int iw2 = (int) Math.round(start.getWidth()  * zoom_factor);
            int ih2 = (int) Math.round(start.getHeight() * zoom_factor);


            int iconSize = (int) Math.round(10 * zoom_factor);
            int gap      = (int) Math.round(4  * zoom_factor);

            List<TrafficLight.Light> lights = tl.getLights();
            Image[] imgs = new Image[lights.size()];
            for (int j = 0; j < lights.size(); j++) {
                TrafficLight.Light light = lights.get(j);
                String path = switch (light.getCurrentState()) {
                    case RED    -> switch (light.getType()) {
                        case STRAIGHT -> "/redlightstraight.png";
                        case LEFT     -> "/redlightleft.png";
                        default       -> "/redlightright.png";
                    };
                    case GREEN  -> switch (light.getType()) {
                        case STRAIGHT -> "/greenlight.png";
                        case LEFT     -> "/greenlightleft.png";
                        default       -> "/greenlightright.png";
                    };
                    case YELLOW -> switch (light.getType()) {
                        case STRAIGHT -> "/yellowlightstraight.png";
                        case LEFT     -> "/yellowlightleft.png";
                        default       -> "/yellowlightright.png";
                    };
                    default    -> null;
                };
                imgs[j] = path != null ? imageManager.loadImageAsImage(path) : null;
            }

            List<TrafficLight.Light> lights2 = tl2.getLights();
            Image[] imgs2 = new Image[lights2.size()];
            for (int j = 0; j < lights2.size(); j++) {
                TrafficLight.Light light = lights2.get(j);
                String path = switch (light.getCurrentState()) {
                    case RED    -> switch (light.getType()) {
                        case STRAIGHT -> "/redlightstraight.png";
                        case LEFT     -> "/redlightleft.png";
                        default       -> "/redlightright.png";
                    };
                    case GREEN  -> switch (light.getType()) {
                        case STRAIGHT -> "/greenlight.png";
                        case LEFT     -> "/greenlightleft.png";
                        default       -> "/greenlightright.png";
                    };
                    case YELLOW -> switch (light.getType()) {
                        case STRAIGHT -> "/yellowlightstraight.png";
                        case LEFT     -> "/yellowlightleft.png";
                        default       -> "/yellowlightright.png";
                    };
                    default    -> null;
                };
                imgs2[j] = path != null ? imageManager.loadImageAsImage(path) : null;
            }

            if (road.isHorizontal()) {
                int xOff = 0;
                int xOff2 = 0;
                for (Image img : imgs) {
                    if (img != null) {
                        gc.drawImage(img, ix + xOff - 2*iconSize -gap, iy - iconSize, iconSize, iconSize, this);
                    }
                    xOff += iconSize + gap;
                }
                for (Image img : imgs2) {
                    if (img != null) {
                        gc.drawImage(img,ix2 + xOff2 + iw2,iy2 + gap + ih2,iconSize,iconSize,this);
                    }
                    xOff2 += iconSize + gap;
                }
            }
            else{
                int yOff = 0;
                for (Image img : imgs) {
                    if (img != null) {
                        gc.drawImage(img, ix + iw, iy + yOff - 2 * iconSize -gap, iconSize, iconSize, this);
                    }
                    yOff += iconSize + gap;
                }
                int yOff2 = 0;
                for (Image img : imgs2) {
                    if (img != null) {
                        gc.drawImage( img,ix2 - iconSize, iy2 + yOff2 + ih2,iconSize,iconSize,this);
                    }
                    yOff2 += iconSize + gap;
                }
            }
        }
    }

    /**
     * Sets the panel that displays statistics related to the map
     *
     * @param panel the statistics panel
     */
    public void setStatisticsPanel(StatisticsPanel panel) {
        this.statisticsPanel = panel;
    }

    /**
     * Returns the current city map being displayed
     *
     * @return the {@link CityMap}
     */
    public CityMap getMap() {
        return map;
    }

    /**
     * Updates the map to be displayed and repaints the panel
     *
     * @param map the new {@link CityMap} to display
     */
    public void setMap(CityMap map) {
        this.map = map;
        repaint();
    }

}
