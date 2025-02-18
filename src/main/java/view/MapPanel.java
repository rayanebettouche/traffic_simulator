package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;

import model.CityMap;
import model.Intersection;
import model.Road;

public class MapPanel extends JPanel {
    private CityMap map;
    private double zoom_factor = 1.0;

    public MapPanel() {
        super();
        setLayout(null);
        try {
            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {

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

                    plus.setBounds(getWidth() - 70, 20, 30, 30);
                    minus.setBounds(getWidth() - 110, 20, 30, 30);
                    add(plus);
                    add(minus);
                    drawMap();
                    revalidate();
                    repaint();
                }
            });

        } catch (

        Exception e) {
            e.printStackTrace();
        }
    }

    public MapPanel(CityMap map) {
        this();
        this.map = map;
    }

    public void drawMap() {
        for (Intersection intersection : map.getIntersections()) {
            IntersectionView intersectionView = new IntersectionView(intersection);
            intersectionView.setBounds((int) intersection.getX(), (int) intersection.getY(), intersection.getWidth(),
                    intersection.getHeight());
            add(intersectionView);

        }
        for (Road road : map.getRoads()) {
            RoadView roadView = new RoadView(road);
            if (!road.isVertical) {
                roadView.setBounds((int) (road.getStartIntersection().getX() + road.getStartIntersection().getWidth()),
                        (int) road.getStartIntersection().getY(), (int) road.getWidth(), (int) road.getLength());
                System.out.println("la position x de la route " + road.getStartIntersection().getX());
            } else {
                roadView.setBounds((int) road.getStartIntersection().getX(),
                        (int) (road.getStartIntersection().getY() + road.getStartIntersection().getHeight()),
                        (int) road.getWidth(), (int) road.getLength());
                System.out.println("la position x de la route " + road.getStartIntersection().getX());
            }
            add(new RoadView(road));
        }

    }

    public void zoom_In() {
        if (zoom_factor < 3) {
            zoom_factor += 0.2;
        }
    }

    public void zoom_Out() {
        if (zoom_factor > 0.3) {
            zoom_factor -= 0.2;
        }
    }

    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);
    }

}
