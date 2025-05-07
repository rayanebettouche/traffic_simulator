package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.LayoutManager;
import java.awt.Rectangle;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToolBar;
import javax.swing.border.Border;

import controller.EditorController;
import model.CityMap;
import model.Intersection;
import utils.ImageManager;

public class MapEditor extends JPanel {

    private JToolBar toolBar;
    private JPanel mapPanel;
    private JPanel toolbarPanel;
    private EditorController controller;

    public MapEditor(CityMap city) {
        super();
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(3000, 3000));
        mapPanel = new MapCanvas();
        mapPanel.setLayout(null);
        toolbarPanel = new JPanel();
        toolBar.add(createToolBar());
        add(toolBar,BorderLayout.NORTH);
        add(mapPanel,BorderLayout.CENTER);



    }

    public JToolBar createToolBar() {
        ImageManager imageManager = ImageManager.getInstance();
        JButton addRoad = new JButton(imageManager.loadImage("/addRoad.png"));
        addRoad.setToolTipText("Add a Road");
        JButton addVehicle = new JButton(imageManager.loadImage("/addVehicle.png"));
        addVehicle.setToolTipText("Add a Vehicle");
        JButton accept = new JButton(imageManager.loadImage("/accept.png"));
        accept.setToolTipText("Apply changes");
        JButton deletCmp = new JButton(imageManager.loadImage("/deletCmp.png"));
        deletCmp.setToolTipText("Delet a component");
        JToolBar toolBar = new JToolBar();
        toolBar.add(addRoad);
        toolBar.add(addVehicle);
        toolBar.add(accept);
        toolBar.add(deletCmp);
        return toolBar;

    }

    @Override
    protected void paintComponent(Graphics gc) {
        MapPanel.drawMap(mapPanel.getGraphics(), controller.getUpdatedCity(), 1, this);
    }

    private class MapCanvas extends JPanel {
        public MapCanvas() {
            super();
            setLayout(null); 
            add(new JScrollPane(this));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (controller != null) {
                MapPanel.drawMap(g, controller.getUpdatedCity(), 1, this);
            }
        }
    }
}
