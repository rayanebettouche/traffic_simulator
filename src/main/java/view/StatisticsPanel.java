package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.BorderLayout;
import java.awt.Font;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import model.Buildings;
import model.Intersection;
import model.Road;
import model.Selectable;
import model.Statistics;
import model.Vehicules.Vehicles;
import controller.SelectorEditor;
import controller.Selector.SELECTABLE;

/**
 * Class for the statistics view of the traffic
 */
class StatisticsPanel extends JPanel {

    private Statistics statistics;
    private MapPanel mapPanel;
    private JLabel averageDistanceLabel;
    private JLabel averageTravelTimeLabel;
    private JLabel fuelConsumptionLabel;
    private JLabel averageSpeedLabel;
    private JLabel averageWaitLabel;
    private JLabel trafficJamLabel;
    private JLabel roadTraversalTimeLabel;
    //statistics for the vehicls;
    private JLabel distance_to_end;
    private JLabel width;
    private JLabel height;
    private JLabel speed;
    private JLabel traveledDistance;
    private JLabel time_to_end;
    private JLabel maxSpeed;
    private JLabel accelerationSpeed;

    private JLabel intersectionId;
    private JLabel intersectionName;
    private JLabel intersectionX;
    private JLabel intersectionY;
    private JLabel intersectionWidth;
    private JLabel intersectionHeight;

    private JLabel buildingWidth;
    private JLabel buildingLength;

    private JLabel roadId;
    private JLabel roadName;
    private JLabel roadMaxSpeed;
    private JLabel roadNumLanes;
    private JLabel roadLength;
   
    private JScrollPane scrollPane;
    private JButton addRoadButton;
    private JButton removeButton;
    private JButton addBuildingButton;
    private JButton saveMapButton;
    private JButton deselectButton;
    private SelectorEditor selectorEditor;


    /**
     * Constructs a StatisticsPanel with the given statistics
     *
     * @param statistics statistics model containing the stats to display
     */
    public StatisticsPanel(Statistics statistics) {
        super();
        this.statistics = statistics;
        this.selectorEditor = SelectorEditor.getInstance();

        setBackground(new Color(45, 59, 80));
        // Title label
        JLabel title = new JLabel("Statistics");
        title.setFont(new Font("Arial", Font.BOLD, 40));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);
        title.setBorder(new EmptyBorder(20, 20, 20, 10));
        setLayout(new BorderLayout());
        add(title, BorderLayout.NORTH);

        // Panel for statistics labels
        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setBorder(new EmptyBorder(10, 20, 20, 10));
        statsPanel.setBackground(new Color(52, 73, 95));
        String[] option = { "Road statistics", "Vehicles statiistics", "Buildings statics", "Intersections statistics",
                "Autre" };
        JComboBox<String> options = new JComboBox<>(option);
        options.setMaximumSize(new Dimension(500, 40));
        options.setVisible(true);

        // Initialize labels with padding
        averageDistanceLabel = createStyledLabel();
        averageTravelTimeLabel = createStyledLabel();
        fuelConsumptionLabel = createStyledLabel();
        averageSpeedLabel = createStyledLabel();
        averageWaitLabel = createStyledLabel();
        trafficJamLabel = createStyledLabel();
        roadTraversalTimeLabel = createStyledLabel();

        speed = createStyledLabel();
        traveledDistance = createStyledLabel();
        width = createStyledLabel();
        maxSpeed = createStyledLabel();
        accelerationSpeed = createStyledLabel();

        roadId = createStyledLabel();
        roadName = createStyledLabel();
        roadMaxSpeed = createStyledLabel();
        roadNumLanes = createStyledLabel();
        roadLength = createStyledLabel();
        intersectionId = createStyledLabel();

        intersectionId = createStyledLabel();
        intersectionName = createStyledLabel();
        intersectionX = createStyledLabel();
        intersectionY = createStyledLabel();
        intersectionWidth = createStyledLabel();
        intersectionHeight = createStyledLabel();

        buildingLength = createStyledLabel();
        buildingWidth = createStyledLabel();

        // Add labels to the statPanel
        statsPanel.add(options);
        statsPanel.add(averageDistanceLabel);
        statsPanel.add(averageTravelTimeLabel);
        statsPanel.add(fuelConsumptionLabel);
        statsPanel.add(averageSpeedLabel);
        statsPanel.add(averageWaitLabel);
        statsPanel.add(trafficJamLabel);
        statsPanel.add(roadTraversalTimeLabel);
        statsPanel.add(speed);
        statsPanel.add(width);
        statsPanel.add(traveledDistance);
        statsPanel.add(maxSpeed);
        statsPanel.add(accelerationSpeed);
        statsPanel.add(roadId);
        statsPanel.add(roadName);
        statsPanel.add(roadMaxSpeed);
        statsPanel.add(roadNumLanes);
        statsPanel.add(roadLength);
        statsPanel.add(intersectionId);
        statsPanel.add(intersectionName);
        statsPanel.add(intersectionX);
        statsPanel.add(intersectionY);
        statsPanel.add(intersectionWidth);
        statsPanel.add(intersectionHeight);
        statsPanel.add(buildingLength);
        statsPanel.add(buildingWidth);

        // Add map edit buttons to statsPanel
        addRoadButton = new JButton("Add Road");
        removeButton = new JButton("Remove");
        addBuildingButton = new JButton("Add Building");
        deselectButton = new JButton("Deselect");
        saveMapButton = new JButton("Save Map");

        addRoadButton.setVisible(selectorEditor.getEditorMode());
        removeButton.setVisible(selectorEditor.getEditorMode());
        addBuildingButton.setVisible(selectorEditor.getEditorMode());
        deselectButton.setVisible(selectorEditor.getEditorMode());
        saveMapButton.setVisible(selectorEditor.getEditorMode());

        addRoadButton.addActionListener(e -> addRoad());
        removeButton.addActionListener(e -> remove());
        addBuildingButton.addActionListener(e -> addBuilding());
        deselectButton.addActionListener(e -> selectorEditor.deselect());
        saveMapButton.addActionListener(e -> saveMap());
        
        statsPanel.add(addRoadButton);
        statsPanel.add(removeButton);
        statsPanel.add(addBuildingButton);
        statsPanel.add(deselectButton);
        statsPanel.add(saveMapButton);

        add(statsPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS)); // Vertical layout
        buttonPanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        buttonPanel.setBackground(new Color(45, 59, 80));

        JButton editButton = new JButton("Map Edit");
        editButton.setFont(new Font("Arial", Font.BOLD, 15));
        editButton.setPreferredSize(new Dimension(200, 40));
        editButton.setMaximumSize(new Dimension(200, 40));
        editButton.setBackground(Color.YELLOW);
        editButton.setForeground(Color.BLACK);
        editButton.addActionListener(e -> toggleEditMode());
        
        JButton menuButton = new JButton("Menu");
        menuButton.setFont(new Font("Arial", Font.BOLD, 15));
        menuButton.setPreferredSize(new Dimension(200, 20));
        menuButton.setMaximumSize(new Dimension(200, 20));
        menuButton.setBackground(Color.YELLOW);
        menuButton.setForeground(Color.BLACK);
        menuButton.addActionListener(e -> returnToMenu());

        JButton graphButton = new JButton("Show Traffic Graph");
        graphButton.setFont(new Font("Arial", Font.BOLD, 15));
        graphButton.setBackground(Color.YELLOW);
        graphButton.setForeground(Color.BLACK);
        graphButton.setAlignmentX(CENTER_ALIGNMENT);
        graphButton.addActionListener(e -> {
            List<Integer> trafficData = statistics.getTrafficOverTime(); 
        
            JFrame graphFrame = new JFrame("Traffic Graph");
            graphFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            graphFrame.getContentPane().add(new GraphPanel(trafficData));
            graphFrame.pack();
            graphFrame.setLocationRelativeTo(this); 
            graphFrame.setVisible(true);
        });

       
        buttonPanel.add(graphButton);
        buttonPanel.add(editButton);
        buttonPanel.add(menuButton);
        add(buttonPanel, BorderLayout.SOUTH);
        editButton.setAlignmentX(CENTER_ALIGNMENT);
        menuButton.setAlignmentX(CENTER_ALIGNMENT);

        updateStatistics();
    }

    /**
     * Updates the statistics displayed in the panel
     */
    public void updateStatistics() {
        averageDistanceLabel.setText("Average Distance Traveled: " + statistics.getAverageTravelDistance());
        averageTravelTimeLabel.setText("Average Travel Time: " + statistics.getAverageTravelTime());
        fuelConsumptionLabel.setText("Average Fuel Consumption: " + statistics.getAverageFuelConsumption());
        averageSpeedLabel.setText("Average Speed: " + statistics.getAverageSpeed());
        averageWaitLabel.setText("Average Waiting Time: " + statistics.getAverageWaitingTime());
        List<String> trafficJamRoads = statistics.getTrafficJamRoads();
        if (trafficJamRoads.isEmpty()) {
            trafficJamLabel.setText("No Traffic Jams");
        } else {
            StringBuilder html = new StringBuilder("<html><b> Traffic Jam Roads:</b><br>");
            for (String road : trafficJamRoads) {
                html.append("• ").append(road).append("<br>");
            }
            html.append("</html>");
            trafficJamLabel.setText(html.toString());
        }
    }

    /**
     * Creates a styled JLabel for displaying statistics
     *
     * @return a formatted JLabel instance
     */
    private JLabel createStyledLabel() {
        JLabel label = new JLabel();
        label.setFont(new Font("Arial", Font.PLAIN, 15));
        label.setForeground(Color.WHITE);
        label.setBorder(new EmptyBorder(10, 0, 10, 0));
        return label;
    }

    public JScrollPane getScrollPane() {
        if (scrollPane == null) {
            scrollPane = new JScrollPane(this);
            scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        }
        return scrollPane;
    }

    /**
     * Returns to the menu
     */
    private void returnToMenu() {
        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (topFrame != null) {
            topFrame.setContentPane(new WelcomePanel());
            topFrame.revalidate();
            topFrame.repaint();
        }
    }

    private void toggleEditMode() {
        selectorEditor.toggleEditorMode(); // Toggle editor mode

        boolean isEditMode = selectorEditor.getEditorMode();
        
        addRoadButton.setVisible(isEditMode);
        removeButton.setVisible(isEditMode);
        addBuildingButton.setVisible(isEditMode);
        deselectButton.setVisible(isEditMode);
        saveMapButton.setVisible(isEditMode);

        System.out.println("Editor mode: " + isEditMode);
        revalidate();
        repaint();
    }

    /**
     * Display the stats of a selected element
     * @param selected the element selected
     */
    public void displaySelectedStats(Selectable selected) {
        hideAllSpecificStats();
        if (selected instanceof Road) {
            Road road = (Road) selected;

            roadId.setVisible(true);
            roadName.setVisible(true);
            roadMaxSpeed.setVisible(true);
            roadNumLanes.setVisible(true);
            roadLength.setVisible(true);
            
            roadId.setText("Road id : " + road.getId());
            roadName.setText("Road name : " + road.getName());
            roadMaxSpeed.setText("Max speed : " + road.getMaxSpeed());
            roadNumLanes.setText("Number of lanes : " + road.getNumLanes());
            roadLength.setText("Road length in meters : " + road.getLength());
        } else if (selected instanceof Vehicles) {
            Vehicles v = (Vehicles) selected;

            speed.setVisible(true);
            width.setVisible(true);
            traveledDistance.setVisible(true);

            speed.setText("Speed: " + v.getSpeed());
            width.setText("Width: " + v.getWidth());
            traveledDistance.setText("Traveled Distance: " + v.getDistanceTraveled());
            maxSpeed.setText("Max Speed : " + v.getMaxSpeed());
            accelerationSpeed.setText("Acceleration Speed : " + v.getAccelerationSpeed());
        } else if (selected instanceof Intersection) {
            Intersection i = (Intersection) selected;

            intersectionId.setVisible(true);
            intersectionName.setVisible(true);
            intersectionX.setVisible(true);
            intersectionY.setVisible(true);
            intersectionWidth.setVisible(true);
            intersectionHeight.setVisible(true);

            intersectionId.setText("Intersection id: " + i.getId());
            intersectionName.setText("Intersection name : " + i.getName());
            intersectionX.setText("Intersection x coordinate : " + i.getX());
            intersectionY.setText("Intersection y coordinate : " + i.getY());
            intersectionWidth.setText("Intersection width : " + i.getWidth());
            intersectionHeight.setText("Intersection height : " + i.getHeight());
        } else if (selected instanceof Buildings) {
            Buildings b = (Buildings) selected;

            buildingWidth.setVisible(true);
            buildingLength.setVisible(true);

            buildingWidth.setText("Building Width: " + b.getWidth());
            buildingLength.setText("Building Length: " + b.getLength());
        }
        revalidate();
        repaint();
    }

    private void hideAllSpecificStats() {
        roadId.setVisible(false);
        roadName.setVisible(false);
        roadMaxSpeed.setVisible(false);
        roadNumLanes.setVisible(false);
        roadLength.setVisible(false);
    
        //speed.setVisible(false);
        //width.setVisible(false);
        //traveledDistance.setVisible(false);
        //time_to_end.setVisible(false); 
    
        intersectionId.setVisible(false);
        intersectionName.setVisible(false);
        intersectionX.setVisible(false);
        intersectionY.setVisible(false);
        intersectionWidth.setVisible(false);
        intersectionHeight.setVisible(false);
    
        buildingWidth.setVisible(false);
        buildingLength.setVisible(false);
    }

    private void addRoad(){
        selectorEditor.setEditorType(SELECTABLE.ROAD);
        selectorEditor.addItem(0, 0);
        if (mapPanel != null) {
            mapPanel.repaint();
        }
    }

    private void remove(){
        if (selectorEditor.isSelected()) {
            selectorEditor.delete(
                selectorEditor.getSelectedItem(),
                selectorEditor.getTypeSelected()
            );
            repaint();
        }

    }

    private void addBuilding(){
        selectorEditor.setEditorType(SELECTABLE.BUILDING);
        selectorEditor.addItem(0, 0);
    }

    private void saveMap(){
        String filename = "map.sav";
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(selectorEditor.getCity());
            System.out.println("Map saved to " + filename);
        } catch (IOException e) {
            System.err.println("Error saving: " + e.getMessage());
        }
        repaint();
    }

    public Statistics getStatistics() {
        return statistics;
    }

    public void setMapPanel(MapPanel mapPanel) {
        this.mapPanel = mapPanel;
    }
}