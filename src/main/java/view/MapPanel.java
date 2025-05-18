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
import utils.Direction;
import controller.*;
import controller.Selector.SELECTABLE;

public class MapPanel extends JPanel {
    private CityMap map;
    private double zoom_factor = 1.0;
    int counter = 0;
    final double scale = 1.2;
    private Timer timer;
    private Selector selector;
    private SelectorEditor selectorEditor;
    private StatisticsPanel statisticsPanel;


    public MapPanel() {
        super();
        setLayout(null);
        selectorEditor = SelectorEditor.getInstance();
        setPreferredSize(new Dimension(3000, 3000));
        try {
            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {

                    if (map == null) {
                        map = new CityMap(2 * getWidth(), 2 * getHeight());// initilizes the city
                    }
                    add_labels();
                    selector = new Selector(map);
                    loop();
                    revalidate();
                    repaint();
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    System.out.println("clique detecte");
                    selector.handleselction(e.getX(), e.getY());
                    List<Selectable> items = selector.getSelectedItems();
                    if (!items.isEmpty()) {
                        Selectable picked = items.get(0);
                        SELECTABLE type = selector.getTypeSelected();
                        selectorEditor.handleSelectable(picked, type);
                        statisticsPanel.displaySelectedStats(picked);
                        repaint();
                    }

                }
            });

        } catch (

        Exception e) {
            e.printStackTrace();
        }
    }

    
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
        for (Road road : map.getRoads()) {
            if (road.isSelected()) {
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
                            if(lane.isSelected()){
                                gc.setColor(Color.green);
                                gc.fillRect((int) Math.round(road.getX() * zoom_factor),
                            (int) Math.round((road.getY() + Lane.getLANE_WIDTH() * i) * zoom_factor),
                            (int) Math.round(road.getLength() * zoom_factor),
                            (int) Math.round(Lane.getLANE_WIDTH() * zoom_factor));
                            gc.setColor(Color.GRAY);
                            }
                    Point point = lane.getCenter(50, 20);
                    gc.drawImage(imageManager.loadImageAsImage(lane.getDirectionpath()),
                            (int) Math.round(point.getX() * zoom_factor),
                            (int) Math.round(point.getY() * zoom_factor), (int) (50 * zoom_factor),
                            (int) (20 * zoom_factor), imageObserver);

                    for (Vehicles vehicles : lane.getVehicles()) {
                        int yLane = (lane.getId() - 1) * Lane.getLANE_WIDTH();
                        gc.drawImage(imageManager.loadImageAsImage(vehicles.getImagePath()),
                                (int) (vehicles.getX() * zoom_factor),
                                (int) ((vehicles.getY() + yLane) * zoom_factor), (int) (vehicles.getLength() * zoom_factor),
                                (int) (vehicles.getWidth() * zoom_factor), imageObserver);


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
                            if(lane.isSelected()){
                                gc.setColor(Color.green);
                                gc.fillRect((int) Math.round(road.getX() * zoom_factor),
                            (int) Math.round((road.getY() + Lane.getLANE_WIDTH() * i) * zoom_factor),
                            (int) Math.round(road.getLength() * zoom_factor),
                            (int) Math.round(Lane.getLANE_WIDTH() * zoom_factor));
                            gc.setColor(Color.GRAY);
                            }

                    Point point = lane.getCenter(20, 50);
                    gc.drawImage(imageManager.loadImageAsImage(lane.getDirectionpath()),
                            (int) Math.round(point.getX() * zoom_factor),
                            (int) Math.round(point.getY() * zoom_factor),
                            (int) (20 * zoom_factor), (int) (50 * zoom_factor), imageObserver);

                    for (Vehicles vehicles : lane.getVehicles()) {
                        int xLane = (lane.getId() - 1) * Lane.getLANE_WIDTH();
                        gc.drawImage(imageManager.loadImageAsImage(vehicles.getImagePath()),
                                (int) Math.round((vehicles.getX() + xLane) * zoom_factor),
                                (int) (vehicles.getY() * zoom_factor), (int) (vehicles.getWidth() * zoom_factor),
                                (int) (vehicles.getLength() * zoom_factor), imageObserver);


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
                        (int) (garden.getWidth() * zoom_factor), (int) (garden.getHeight() * zoom_factor), imageObserver);
            } else {
                for (Buildings build : residences.getBuildings()) {
                    gc.drawImage(imageManager.loadImageAsImage(build.getImagePath()),
                            (int) (build.getX() * zoom_factor),
                            (int) (build.getY() * zoom_factor),
                            (int) (build.getWidth() * zoom_factor), (int) (build.getLength() * zoom_factor), imageObserver);

                }
            }
        }

    }
    public void zoom_In() {
        if (zoom_factor < 2) {
            zoom_factor *= scale;
            revalidate();
            repaint();
        }

    }

    public void zoom_Out() {
        if (zoom_factor > 0.3) {
            zoom_factor /= scale;
            revalidate();
            repaint();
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

    }
    public void setStatisticsPanel(StatisticsPanel panel) {
        this.statisticsPanel = panel;
    }

    public CityMap getMap() {
        return map;
    }

    public void setMap(CityMap map) {
        this.map = map;
        repaint();
    }

}
