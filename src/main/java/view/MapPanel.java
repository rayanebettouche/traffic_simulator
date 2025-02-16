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
        for (Intersection intersection : map.getIntersections())
            add(new IntersectionView(intersection));
        for (Road road : map.getRoads())
            add(new RoadView(road));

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
