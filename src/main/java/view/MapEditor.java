package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.lang.ModuleLayer.Controller;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;


import controller.EditorController;
import controller.MapEditorController;
import controller.MapEditorController.EditorMode;
import model.CityMap;
import model.Intersection;
import model.Vehicules.Ambulance;
import model.Vehicules.Vehicles;
import utils.ImageManager;

public class MapEditor extends JPanel {

    private JToolBar toolBar;
    private JPanel mapPanel;
    private JPanel toolbarPanel;
    private MapEditorController controller;
    private int gridSize = 20; // Size of one grid cell in pixels
    private Intersection firstSelectedIntersection = null;
    private Intersection secondSelectedIntersection = null;
    private int roadIdCounter = 1;

    public MapEditor(CityMap city) {
        super();
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(3000, 3000));
        mapPanel = new MapCanvas();
        mapPanel.setLayout(null);
        this.toolbarPanel = new JPanel();
        toolBar = createToolBar();
        toolbarPanel.add(toolBar, BorderLayout.CENTER);
        add(toolbarPanel, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(mapPanel);
        add(scrollPane, BorderLayout.CENTER);
        this.controller = new MapEditorController(city);

    }

    public JToolBar createToolBar() {
        ImageManager imageManager = ImageManager.getInstance();
        JButton addRoad = new JButton(new ImageIcon(
                imageManager.loadImage("/addRoad.png").getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH)));
        addRoad.setToolTipText("Add a Road");
        addRoad.addActionListener(e -> {
            controller.setCurrentMode(EditorMode.ADD_ROAD);
            firstSelectedIntersection = null;
            secondSelectedIntersection = null;
            JOptionPane.showMessageDialog(this, "Select two intersections to add a road");
        });
        JButton addVehicle = new JButton(new ImageIcon(
                imageManager.loadImage("/addVehicle.png").getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH)));
        addVehicle.setToolTipText("Add a Vehicle");
        addVehicle.addActionListener(e -> {
            controller.setCurrentMode(EditorMode.ADD_VEHICLE);
            JOptionPane.showMessageDialog(this, "Click on a road tile to add a vehicle");
        });
        JButton addIntersection = new JButton(new ImageIcon(
                imageManager.loadImage("/addIntersection.png").getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH)));
        addIntersection.setToolTipText("Add an intersection");
        addIntersection.addActionListener(e -> {
            controller.setCurrentMode(EditorMode.ADD_INTERSECTION);
        });
        JButton accept = new JButton(new ImageIcon(
                imageManager.loadImage("/accept.png").getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH)));
        accept.setToolTipText("Apply changes");
        accept.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this, "voulez vous valider les changements?", "Accept",
                    JOptionPane.YES_NO_CANCEL_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                controller.updateMap();
            }
        });
        JButton deletCmp = new JButton(new ImageIcon(
                imageManager.loadImage("/deletCmp.png").getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH)));
        deletCmp.setToolTipText("Delet a component");
        deletCmp.addActionListener(e -> {
        controller.setCurrentMode(EditorMode.DELETE_COMPONENT);
        JOptionPane.showMessageDialog(this, "Click on an element to delete");
    });

        JButton clearMap = new JButton(new ImageIcon(
                imageManager.loadImageAsImage("/clear.png").getScaledInstance(50, 50, Image.SCALE_SMOOTH)));
        clearMap.setToolTipText("Clear the map");
        clearMap.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure to clear the map? if you confirm there is no way to reset this version",
                    "confirmation", JOptionPane.YES_NO_CANCEL_OPTION);

            if (confirm == JOptionPane.YES_OPTION)
                controller.clearMap();
                mapPanel.repaint(); 
        });

        JButton exit = new JButton(new ImageIcon(
                imageManager.loadImageAsImage("/exit.png").getScaledInstance(50, 50, Image.SCALE_SMOOTH)));
        exit.setToolTipText("Exit");
        exit.addActionListener(e -> {
            int warning = JOptionPane.showConfirmDialog(this, "Do you want to save the changes before exiting?", "Save changes",
                    JOptionPane.YES_NO_CANCEL_OPTION);
            if (warning == JOptionPane.YES_OPTION) {
                controller.updateMap();
                exit();
            }
            if (warning == JOptionPane.NO_OPTION){
                exit();
            }
        });
        JToolBar toolBar = new JToolBar();
        toolBar.setPreferredSize(new Dimension(1000, 100));
        toolBar.add(addRoad);
        toolBar.add(addVehicle);
        toolBar.add(addIntersection);
        toolBar.add(accept);
        toolBar.add(deletCmp);
        toolBar.add(clearMap);
        toolBar.add(exit);
        return toolBar;

    }

    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);

    }

    private class MapCanvas extends JPanel {
        public MapCanvas() {
            super();
            setLayout(null);
            addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            // Set color to light gray for the grid lines
            g.setColor(java.awt.Color.LIGHT_GRAY);

            int width = getWidth(); // Width of the panel
            int height = getHeight(); // Height of the panel

            // Draw vertical grid lines
            for (int x = 0; x <= width; x += gridSize) {
                g.drawLine(x, 0, x, height);
            }

            // Draw horizontal grid lines
            for (int y = 0; y <= height; y += gridSize) {
                g.drawLine(0, y, width, y);
            }

            if (controller != null) {
                // Draw the city map including roads and intersections
                MapPanel.drawMap(g, controller.getUpdatedCity(), 1, this);

                // Highlight occupied grid cells in red
                boolean[][] gridOccupied = controller.getGridOccupied();
                if (gridOccupied != null) {
                    if (controller.getCurrentMode() == EditorMode.ADD_INTERSECTION){
                        g.setColor(java.awt.Color.RED);
                        for (int i = 0; i < gridOccupied.length; i++) {
                            for (int j = 0; j < gridOccupied[0].length; j++) {
                                if (gridOccupied[i][j]) {
                                    // Draw a red-filled rectangle for each occupied cell
                                    g.fillRect(i * gridSize, j * gridSize, gridSize, gridSize);
                                }
                            }
                        }
                    }
                    if (controller.getCurrentMode() == EditorMode.ADD_ROAD){
                        g.setColor(java.awt.Color.BLUE); // Road color
                        for (var road : controller.getUpdatedCity().getRoads()) {
                            Intersection start = road.getStartIntersection();
                            Intersection end = road.getEndIntersection();

                            int x1 = start.getX();
                            int y1 = start.getY();
                            int x2 = end.getX();
                            int y2 = end.getY();

                            // Draw a cell between intersections
                            if (x1 == x2) {
                                // Vertical road
                                int minY = Math.min(y1, y2);
                                int maxY = Math.max(y1, y2);
                                for (int y = minY; y <= maxY; y++) {
                                    g.fillRect(x1 * gridSize, y * gridSize, gridSize, gridSize);
                                }
                            } else if (y1 == y2) {
                                // Horizontal road
                                int minX = Math.min(x1, x2);
                                int maxX = Math.max(x1, x2);
                                for (int x = minX; x <= maxX; x++) {
                                    g.fillRect(x * gridSize, y1 * gridSize, gridSize, gridSize);
                                }
                            }
                        }
                    }
                    if (controller.getCurrentMode() == EditorMode.ADD_VEHICLE){
                        g.setColor(java.awt.Color.ORANGE);
                        for (Vehicles v : controller.getUpdatedCity().getVehicles()) {
                            int x = (int) v.getX() * gridSize;
                            int y = (int) v.getY() * gridSize;
                            g.fillOval(x + 5, y + 5, gridSize - 10, gridSize - 10);
                        }
                    }
                    g.setColor(java.awt.Color.RED);
                    for (Intersection inter : controller.getUpdatedCity().getIntersections()) {
                        int x = inter.getX() * gridSize;
                        int y = inter.getY() * gridSize;
                        g.fillRect(x, y, gridSize, gridSize);
                    }
                }
            }
        }
    }

    public void exit() {
        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (topFrame != null) {
            topFrame.setContentPane(new WelcomePanel()); 
            topFrame.revalidate();
            topFrame.repaint();
        }
    }

    private void handleClick(int x, int y) {
        int gridX = x / gridSize;
        int gridY = y / gridSize;
        if (controller.getCurrentMode() == EditorMode.ADD_INTERSECTION) {
            int id = controller.getUpdatedCity().getIntersections().size() + 1;
            String name = "Intersection " + id;

            boolean success = controller.addIntersection(id, name, gridX, gridY);
            if (!success) {
                JOptionPane.showMessageDialog(this, "Cannot add intersection at (" + gridX + "," + gridY + ").");
            }
            repaint();
        }
        if (controller.getCurrentMode() == EditorMode.ADD_ROAD) {
            Intersection clickedIntersection = controller.getIntersectionAt(gridX, gridY);
            if (clickedIntersection == null) {
                JOptionPane.showMessageDialog(this, "Please click on an intersection");
                return;
            }

            if (firstSelectedIntersection == null) {
                firstSelectedIntersection = clickedIntersection;
                JOptionPane.showMessageDialog(this, "First intersection selected: " + firstSelectedIntersection.getName());
            } else {
                secondSelectedIntersection = clickedIntersection;
                // Check horizontal or vertical alignment
                if (firstSelectedIntersection.getX() != secondSelectedIntersection.getX() &&
                    firstSelectedIntersection.getY() != secondSelectedIntersection.getY()) {
                    JOptionPane.showMessageDialog(this, "The road must be horizontal or vertical");
                    // reset selection to retry
                    firstSelectedIntersection = null;
                    secondSelectedIntersection = null;
                    return;
                }
                
                // add a road with addRoad of MapEditorController
                String label1 = "";
                String label2 = "";

                if (firstSelectedIntersection.getY() == secondSelectedIntersection.getY()) {
                    // Horizontal
                    label1 = "number of lanes left to right";
                    label2 = "number of lanes right to left";
                } else if (firstSelectedIntersection.getX() == secondSelectedIntersection.getX()) {
                    // Vertical
                    label1 = "number of lanes up to down";
                    label2 = "number of lanes down to up";
                }

                // ask lanes in each direction
                String input1 = JOptionPane.showInputDialog(this, label1, "1");
                if (input1 == null) return; // user cancel the input

                String input2 = JOptionPane.showInputDialog(this, label2, "1");
                if (input2 == null) return;

                try {
                    int lanesForward = Integer.parseInt(input1);
                    int lanesBackward = Integer.parseInt(input2);

                    if (lanesForward + lanesBackward > 3) {
                    JOptionPane.showMessageDialog(this, "number of lanes can't exceed 3");
                    firstSelectedIntersection = null;
                    secondSelectedIntersection = null;
                    return;
                }

                    boolean success = controller.addRoad(
                        roadIdCounter++,
                        "Road " + (roadIdCounter - 1),
                        firstSelectedIntersection,
                        secondSelectedIntersection,
                        50,
                        lanesForward,
                        lanesBackward
                    );

                    if (success) {
                        JOptionPane.showMessageDialog(this, "Road added successfully");
                        repaint();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to add road");
                    }

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "non valid input, please enter a number");
                }

                // reset selection
                firstSelectedIntersection = null;
                secondSelectedIntersection = null;
            }
        }
        if (controller.getCurrentMode() == MapEditorController.EditorMode.DELETE_COMPONENT){
            Intersection intersection = controller.getIntersectionAt(gridX, gridY);
            if (intersection != null) {
                boolean removed = controller.removeIntersection(intersection);
                if (removed) {
                    JOptionPane.showMessageDialog(this, "Intersection deleted");
                    repaint();
                }
            }
        }
        if (controller.getCurrentMode() == EditorMode.ADD_VEHICLE) {
            for (var road : controller.getUpdatedCity().getRoads()) {
                int x1 = road.getStartIntersection().getX();
                int y1 = road.getStartIntersection().getY();
                int x2 = road.getEndIntersection().getX();
                int y2 = road.getEndIntersection().getY();

                boolean isOnRoad = false;
                if (x1 == x2 && gridX == x1 && gridY >= Math.min(y1, y2) && gridY <= Math.max(y1, y2)) {
                    isOnRoad = true; // vertical
                } else if (y1 == y2 && gridY == y1 && gridX >= Math.min(x1, x2) && gridX <= Math.max(x1, x2)) {
                    isOnRoad = true; // horizontal
                }

                if (isOnRoad) {
                    // coordinates
                    int startX = road.getStartIntersection().getX();
                    int startY = road.getStartIntersection().getY();

                    // creates a vehicle
                    Ambulance ambulance = new Ambulance(startX, startY, null, road);

                    // add via controller
                    boolean success = controller.addVehicle(ambulance);

                    if (success) {
                        JOptionPane.showMessageDialog(this, "Vehicle added to road " + road.getName());
                        repaint();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to add vehicle");
                    }
                    return; // Stop after finding the first road clicked
                }
            }
            JOptionPane.showMessageDialog(this, "Click on a road tile to add a vehicle");
        }
    }
}
