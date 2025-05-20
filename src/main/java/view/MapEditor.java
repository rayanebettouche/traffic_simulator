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
import java.util.List;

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
import model.Lane;
import model.Road;
import model.Vehicules.Ambulance;
import model.Vehicules.Car;
import model.Vehicules.Motorcycle;
import model.Vehicules.SportCar;
import model.Vehicules.Truck;
import model.Vehicules.Vehicles;
import utils.ImageManager;

/**
 * The MapEditor class provides a graphical editor for a CityMap object,
 * allowing the user to interactively add intersections, roads, and vehicles,
 * and to delete components
 *
 * It integrates a toolbar for mode selection and a grid-based panel for the map
 */
public class MapEditor extends JPanel {

    // UI Components
    private JToolBar toolBar;
    private JPanel mapPanel;
    private JPanel toolbarPanel;

    // Controller handling map modifications
    private MapEditorController controller;

    // Grid cell size in pixels
    private int gridSize = 20;

    // Intersections for road creation
    private Intersection firstSelectedIntersection = null;
    private Intersection secondSelectedIntersection = null;

    // Auto-incremented road ID counter
    private int roadIdCounter = 1;

    /**
     * Constructs a new MapEditor panel with the specified city map
     *
     * @param city The CityMap to edit
     */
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
        printcels();

    }

    public void printcels() {
        for (int i = 0; i < controller.getGridOccupied().length; i++) {
            for (int j = 0; j < controller.getGridOccupied()[0].length; i++) {
                if (controller.getGridOccupied()[i][j]) {
                    System.out.print(" true ");
                } else {
                    System.out.print(" false ");
                }
            }
            System.out.println();
        }
    }

    /**
     * Creates the toolbar containing buttons for the editor actions
     *
     * @return The initialized JToolBar
     */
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
            String[] vehicleTypes = { "Ambulance", "Car", "Motorcycle", "SportCar", "Truck" };
            String selectedType = (String) JOptionPane.showInputDialog(
                    this,
                    "Choose the vehicle type:",
                    "Vehicle Selection",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    vehicleTypes,
                    vehicleTypes[0]);

            if (selectedType == null)
                return; // user canceled the choice
            controller.setSelectedVehicleType(selectedType);
            controller.setCurrentMode(EditorMode.ADD_VEHICLE);
            JOptionPane.showMessageDialog(this, "Click on a road tile to add a " + selectedType);
        });
        JButton addIntersection = new JButton(new ImageIcon(
                imageManager.loadImage("/addIntersection.png").getImage().getScaledInstance(50, 50,
                        Image.SCALE_SMOOTH)));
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
                controller.saveMapToFile("personnalisedMap.txt");
            }
        });

        JButton save = new JButton(new ImageIcon(
                imageManager.loadImage("/save.jpg").getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH)));
        save.setToolTipText("Save changes");
        save.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this, "do you want to save the changes", "save",
                    JOptionPane.YES_NO_CANCEL_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                controller.saveMapToFile("personnalisedMap.txt");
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
            int warning = JOptionPane.showConfirmDialog(this, "Do you want to save the changes before exiting?",
                    "Save changes",
                    JOptionPane.YES_NO_CANCEL_OPTION);
            if (warning == JOptionPane.YES_OPTION) {
                controller.updateMap();
                exit();
            }
            if (warning == JOptionPane.NO_OPTION) {
                exit();
            }
        });
        JToolBar toolBar = new JToolBar();
        toolBar.setPreferredSize(new Dimension(1000, 100));
        toolBar.add(addRoad);
        toolBar.add(addVehicle);
        toolBar.add(addIntersection);
        toolBar.add(accept);
        toolBar.add(save);
        toolBar.add(deletCmp);
        toolBar.add(clearMap);
        toolBar.add(exit);
        return toolBar;

    }

    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);

    }

    /**
     * A JPanel for rendering the map grid and elements
     */
    private class MapCanvas extends JPanel {

        /**
         * Constructs the canvas and registers mouse click listener
         */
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

        /**
         * Renders the grid and city map components (roads, intersections, vehicles)
         *
         * @param g The Graphics context
         */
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
                    if (controller.getCurrentMode() == EditorMode.ADD_INTERSECTION) {
                        g.setColor(java.awt.Color.RED);
                        for (int i = 0; i < gridOccupied.length; i++) {
                            for (int j = 0; j < gridOccupied[0].length; j++) {
                                if (gridOccupied[i][j]) {
                                    // Draw a red-filled rectangle for intersections
                                    g.fillRect(i * gridSize, j * gridSize, gridSize, gridSize);
                                }
                            }
                        }
                    }
                    if (controller.getCurrentMode() == EditorMode.ADD_ROAD) {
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
                    if (controller.getCurrentMode() == EditorMode.ADD_VEHICLE) {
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

    /**
     * Switches the view back to the welcome panel, exiting the editor
     */
    public void exit() {
        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (topFrame != null) {
            topFrame.setContentPane(new WelcomePanel());
            topFrame.revalidate();
            topFrame.repaint();
        }
    }

    /**
     * Handles clicks on the grid based on the current editor mode
     *
     * @param x The x pixel coordinate of the click
     * @param y The y pixel coordinate of the click
     */
    private void handleClick(int x, int y) {
        int gridX = x / gridSize;
        int gridY = y / gridSize;

        // Add Intersection
        if (controller.getCurrentMode() == EditorMode.ADD_INTERSECTION) {
            System.out.println("je suis en mode interresction");
            int id = controller.getUpdatedCity().getIntersections().size() + 1;
            String name = "Intersection " + id;
            // Verify if tile is occupied
            if (!controller.isGridFree(gridX, gridY)) {
                System.out.println("la cellule clique  est occupe");
                JOptionPane.showMessageDialog(this, "Tile (" + gridX + "," + gridY + ") already occupied");
                return; // we don't continue
            }

            boolean success = controller.addIntersection(id, name, gridX, gridY);
            if (!success) {
                JOptionPane.showMessageDialog(this, "Cannot add intersection at (" + gridX + "," + gridY + ").");
            }
            repaint();
        }

        // Add Road between two selected intersections
        if (controller.getCurrentMode() == EditorMode.ADD_ROAD) {
            Intersection clickedIntersection = controller.getIntersectionAt(gridX, gridY);
            if (clickedIntersection == null) {
                JOptionPane.showMessageDialog(this, "Please click on an intersection");
                return;
            }

            if (firstSelectedIntersection == null) {
                firstSelectedIntersection = clickedIntersection;
                JOptionPane.showMessageDialog(this,
                        "First intersection selected: " + firstSelectedIntersection.getName());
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
                if (input1 == null)
                    return; // user cancel the input

                String input2 = JOptionPane.showInputDialog(this, label2, "1");
                if (input2 == null)
                    return;

                try {
                    int lanesForward = Integer.parseInt(input1);
                    int lanesBackward = Integer.parseInt(input2);

                    if (lanesForward + lanesBackward > 3) {
                        JOptionPane.showMessageDialog(this, "number of lanes can't exceed 3");
                        firstSelectedIntersection = null;
                        secondSelectedIntersection = null;
                        return;
                    }

                    if (lanesForward + lanesBackward < 1) {
                        JOptionPane.showMessageDialog(this, "a road must have at least 1 lane");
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
                            lanesBackward);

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

        // Delete selected component
        if (controller.getCurrentMode() == MapEditorController.EditorMode.DELETE_COMPONENT) {
            Intersection intersection = controller.getIntersectionAt(gridX, gridY);
            if (intersection != null) {
                boolean removed = controller.removeIntersection(intersection);
                if (removed) {
                    JOptionPane.showMessageDialog(this, "Intersection deleted");
                    repaint();
                }
            } else {
                Road road = controller.getRoadAt(gridX, gridY);
                if (road != null) {
                    boolean removed = controller.removeRoad(road);
                    if (removed) {
                        JOptionPane.showMessageDialog(this, "Road deleted");
                        repaint();
                    }
                }
            }
        }

        // Add vehicle to road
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
                    List<Lane> lanes = road.getLanes();
                    if (!lanes.isEmpty()) {
                        Lane selectedLane = lanes.get(0);

                        Vehicles vehicle = null;
                        String type = controller.getSelectedVehicleType();
                        switch (type) {
                            case "Ambulance":
                                vehicle = new Ambulance(gridX, gridY, selectedLane, road);
                                break;
                            case "Car":
                                vehicle = new Car(gridX, gridY, selectedLane, road);
                                break;
                            case "Motorcycle":
                                vehicle = new Motorcycle(gridX, gridY, selectedLane, road);
                                break;
                            case "SportCar":
                                vehicle = new SportCar(gridX, gridY, selectedLane, road);
                                break;
                            case "Truck":
                                vehicle = new Truck(gridX, gridY, selectedLane, road);
                                break;
                            default:
                                JOptionPane.showMessageDialog(this, "Unknown vehicle type");
                                return;
                        }
                        boolean success = controller.addVehicle(vehicle);

                        if (success) {
                            JOptionPane.showMessageDialog(this, type + " added in road : " + road.getName());
                            repaint();
                        } else {
                            JOptionPane.showMessageDialog(this, "Failed to add vehicle");
                        }
                    } else {
                        JOptionPane.showMessageDialog(this, "No lanes on this road");
                    }
                    return; // Stop after finding the first road clicked
                }
            }
            JOptionPane.showMessageDialog(this, "Click on a road tile to add a vehicle");
        }
    }
}
