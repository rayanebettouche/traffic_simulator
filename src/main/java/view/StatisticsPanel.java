package view;

import java.awt.*;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.List;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import model.Autosave;
import model.Buildings;
import model.Intersection;
import model.Road;
import model.Selectable;
import model.Statistics;
import model.Vehicules.Vehicles;
import controller.Audio;
import controller.SelectorEditor;
import controller.Selector.SELECTABLE;
/**
 * Panel displaying statistics about the traffic simulation, including roads, vehicles,
 * intersections, and buildings
 */
public class StatisticsPanel extends JPanel {

    private final Statistics statistics; // Statistics data
    private final SelectorEditor selectorEditor; // Editor controller for map edition
    private MapPanel mapPanel; // Associated map panel

    // Statistic labels
    private JLabel averageDistanceLabel, averageTravelTimeLabel, fuelConsumptionLabel, averageSpeedLabel,
                   averageWaitLabel, trafficJamLabel, roadTraversalTimeLabel;
    private JLabel speed, traveledDistance, width, maxSpeed, accelerationSpeed,totalVehicles;
    private JLabel roadId, roadName, roadMaxSpeed, roadNumLanes, roadLength, totalRoads;
    private JLabel intersectionId, intersectionName, intersectionX, intersectionY, intersectionWidth, intersectionHeight, totalIntersections;
    private JLabel buildingWidth, buildingLength, totalBuildings;

    // Map editor buttons
    private JButton addRoadButton, removeButton, addBuildingButton, deselectButton, saveMapButton;
    private JScrollPane scrollPane;

    private JComboBox<String> options;

    /**
     * Constructs a StatisticsPanel with the provided statistics
     *
     * @param statistics the statistics data 
     */
    public StatisticsPanel(Statistics statistics) {
        super(new BorderLayout());
        this.statistics = statistics;
        this.selectorEditor = SelectorEditor.getInstance();

        setBackground(new Color(45, 59, 80));
        initTitle();
        initMainPanel();
        initBottomButtons();
        updateStatistics();
    }

    /**
     * Initializes and adds the title label
     */
    private void initTitle() {
        JLabel title = createStyledTitle("Statistics");
        add(title, BorderLayout.NORTH);
    }

    /**
     * Initializes the central panel containing all statistics and editor controls
     */
    private void initMainPanel() {
        JPanel statsPanel = createStatsPanel();
        options = new JComboBox<>(new String[]{"Road statistics", "Vehicles statistics", "Buildings statistics", "Intersections statistics", "Other"});
        options.setMaximumSize(new Dimension(500, 40));
        options.addActionListener(e -> updateStatsVisibilityByCategory());
        statsPanel.add(options);

        initializeLabels(statsPanel);
        initializeEditorButtons(statsPanel);

        add(statsPanel, BorderLayout.CENTER);
    }

    /**
     * Creates a panel used to hold the statistics labels
     *
     * @return the initialized statistics panel
     */
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(52, 73, 95));
        panel.setBorder(new EmptyBorder(10, 20, 20, 10));
        return panel;
    }

    /**
     * Initializes all statistics labels and adds them to the given panel
     *
     * @param panel the container panel
     */
    private void initializeLabels(JPanel panel) {
        averageDistanceLabel = addLabel(panel);
        averageTravelTimeLabel = addLabel(panel);
        fuelConsumptionLabel = addLabel(panel);
        averageSpeedLabel = addLabel(panel);
        averageWaitLabel = addLabel(panel);
        trafficJamLabel = addLabel(panel);
        roadTraversalTimeLabel = addLabel(panel);

        speed = addLabel(panel);
        width = addLabel(panel);
        traveledDistance = addLabel(panel);
        maxSpeed = addLabel(panel);
        accelerationSpeed = addLabel(panel);
        totalVehicles = addLabel(panel);

        roadId = addLabel(panel);
        roadName = addLabel(panel);
        roadMaxSpeed = addLabel(panel);
        roadNumLanes = addLabel(panel);
        roadLength = addLabel(panel);
        totalRoads = addLabel(panel);

        intersectionId = addLabel(panel);
        intersectionName = addLabel(panel);
        intersectionX = addLabel(panel);
        intersectionY = addLabel(panel);
        intersectionWidth = addLabel(panel);
        intersectionHeight = addLabel(panel);
        totalIntersections = addLabel(panel);

        buildingWidth = addLabel(panel);
        buildingLength = addLabel(panel);
        totalBuildings = addLabel(panel);

        hideAllSpecificStats();
        averageDistanceLabel.setVisible(false);
        averageTravelTimeLabel.setVisible(false);
        fuelConsumptionLabel.setVisible(false);
        averageSpeedLabel.setVisible(false);
        averageWaitLabel.setVisible(false);
        trafficJamLabel.setVisible(false);
        roadTraversalTimeLabel.setVisible(false);
        totalBuildings.setVisible(false);
        totalIntersections.setVisible(false);
        totalRoads.setVisible(false);
        totalVehicles.setVisible(false);
    }

    /**
     * Initializes the map editor buttons and adds them to the panel
     *
     * @param panel the container panel
     */
    private void initializeEditorButtons(JPanel panel) {
        addRoadButton = createEditorButton("Add Road", e -> addRoad());
        removeButton = createEditorButton("Remove", e -> remove());
        addBuildingButton = createEditorButton("Add Building", e -> addBuilding());
        deselectButton = createEditorButton("Deselect", e -> selectorEditor.deselect());
        saveMapButton = createEditorButton("Save Map", e -> saveMap());

        panel.add(addRoadButton);
        panel.add(removeButton);
        panel.add(addBuildingButton);
        panel.add(deselectButton);
        panel.add(saveMapButton);

        updateEditorButtonsVisibility();
    }

    /**
     * Initializes the bottom menu buttons
     */
    private void initBottomButtons() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(45, 59, 80));
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(new EmptyBorder(20, 0, 20, 0));

        JButton graphButton = createMenuButton("Show Traffic Graph", e -> showTrafficGraph());
        JButton editButton = createMenuButton("Map Edit", e -> toggleEditMode());
        JButton menuButton = createMenuButton("Menu", e -> returnToMenu());

        buttonPanel.add(graphButton);
        buttonPanel.add(editButton);
        buttonPanel.add(menuButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Creates a styled title JLabel
     *
     * @param text the text to display in the title label
     * @return a formatted JLabel representing the title
     */
    private JLabel createStyledTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 40));
        label.setForeground(Color.WHITE);
        label.setAlignmentX(CENTER_ALIGNMENT);
        label.setBorder(new EmptyBorder(20, 20, 20, 10));
        return label;
    }


    /**
     * Creates a styled JLabel, adds it to the specified panel
     *
     * @param panel the panel to which the label will be added
     * @return the created JLabel
     */
    private JLabel addLabel(JPanel panel) {
        JLabel label = createStyledLabel();
        panel.add(label);
        return label;
    }


    /**
     * Creates a styled JLabel with predefined font and color settings
     *
     * @return a formatted JLabel ready to be customized
     */
    private JLabel createStyledLabel() {
        JLabel label = new JLabel();
        label.setFont(new Font("Arial", Font.PLAIN, 15));
        label.setForeground(Color.WHITE);
        label.setBorder(new EmptyBorder(10, 0, 10, 0));
        return label;
    }

    /**
     * Creates a JButton for map editing
     *
     * @param text the text to display on the button
     * @param action the action listener to trigger on click
     * @return the created JButton
     */
    private JButton createEditorButton(String text, java.awt.event.ActionListener action) {
        JButton button = new JButton(text);
        button.addActionListener(action);
        button.setVisible(selectorEditor.getEditorMode());
        return button;
    }

    /**
     * Creates a styled menu JButton 
     *
     * @param text the text to display on the button
     * @param action the action listener to trigger on click
     * @return the created JButton
     */
    private JButton createMenuButton(String text, java.awt.event.ActionListener action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setBackground(Color.YELLOW);
        button.setForeground(Color.BLACK);
        button.setAlignmentX(CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 40));
        button.addActionListener(action);
        return button;
    }

    /**
     * Updates the visibility of map editor buttons based on the current editor mode
     */
    private void updateEditorButtonsVisibility() {
        boolean visible = selectorEditor.getEditorMode();
        addRoadButton.setVisible(visible);
        removeButton.setVisible(visible);
        addBuildingButton.setVisible(visible);
        deselectButton.setVisible(visible);
        saveMapButton.setVisible(visible);
    }

    /**
     * Updates all general traffic statistics displayed on the panel
     */
    public void updateStatistics() {
        averageDistanceLabel.setText("Average Distance Traveled: " + statistics.getAverageTravelDistance() + " meters");
        averageTravelTimeLabel.setText("Average Travel Time: " + statistics.getAverageTravelTime() + " seconds");
        fuelConsumptionLabel.setText("Average Fuel Consumption: " + statistics.getAverageFuelConsumption() + " l/100km");
        averageSpeedLabel.setText("Average Speed: " + statistics.getAverageSpeed() + " km/h");
        averageWaitLabel.setText("Average Waiting Time: " + statistics.getAverageWaitingTime() + " seconds");
        totalVehicles.setText("Total Vehicles : " + statistics.getTotalVehicles());
        totalBuildings.setText("Total Buildings : " + statistics.getTotalBuildings());
        totalIntersections.setText("Total Intersections : " + statistics.getTotalIntersections());
        totalRoads.setText("Total Roads : " + statistics.getTotalRoads());

        List<String> trafficJamRoads = statistics.getTrafficJamRoads();
        if (trafficJamRoads.isEmpty()) {
            trafficJamLabel.setText("No Traffic Jams");
        } else {
            StringBuilder html = new StringBuilder("<html><b>Traffic Jam Roads:</b><br>");
            trafficJamRoads.forEach(road -> html.append("• ").append(road).append("<br>"));
            html.append("</html>");
            trafficJamLabel.setText(html.toString());
        }
    }

    /**
     * Displays a graph showing traffic over time
     */
    private void showTrafficGraph() {
        List<Integer> trafficData = statistics.getTrafficOverTime();
        JFrame graphFrame = new JFrame("Traffic Graph");
        GraphPanel graphPanel = new GraphPanel(trafficData);
        for (int i = 0; i<trafficData.size(); i++){
            graphPanel.addDataPoint(trafficData.get(i));
        }
        graphFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        graphFrame.getContentPane().add(graphPanel);
        graphFrame.pack();
        graphFrame.setLocationRelativeTo(this);
        graphFrame.setVisible(true);
        Audio.playClickSound();
    }

    /**
     * Switches back to the main menu panel
     */
    private void returnToMenu() {
        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (topFrame != null) {
            topFrame.setContentPane(new WelcomePanel());
            topFrame.revalidate();
            topFrame.repaint();
        }
        Autosave.stopAutoSave();
        Audio.playClickSound();
        Audio.stopTrafficAudio();
    }

    /**
     * Toggles the map editor mode and updates button visibility    
     */
    private void toggleEditMode() {
        selectorEditor.toggleEditorMode();
        updateEditorButtonsVisibility();
        revalidate();
        repaint();
        Audio.playClickSound();
    }

    /**
     * Displays detailed statistics for a selected map object
     *
     * @param selected the selected object
     */
    public void displaySelectedStats(Selectable selected) {
        hideAllSpecificStats();

        if (selected instanceof Road road) {
            roadId.setText("Road id : " + road.getId());
            roadName.setText("Road name : " + road.getName());
            roadMaxSpeed.setText("Max speed : " + road.getMaxSpeed() + " km/h");
            roadNumLanes.setText("Number of lanes : " + road.getNumLanes());
            roadLength.setText("Road length in meters : " + road.getLength());
            setVisibleRoadStats(true);
        } else if (selected instanceof Vehicles v) {
            speed.setText("Speed: " + v.getSpeed() + " km/h");
            width.setText("Width: " + v.getWidth());
            traveledDistance.setText("Traveled Distance: " + v.getDistanceTraveled() + " meters");
            maxSpeed.setText("Max Speed: " + v.getMaxSpeed());
            accelerationSpeed.setText("Acceleration Speed: " + v.getAccelerationSpeed() + " m/s^2");
            setVisibleVehicleStats(true);
        } else if (selected instanceof Intersection i) {
            intersectionId.setText("Intersection id: " + i.getId());
            intersectionName.setText("Intersection name: " + i.getName());
            intersectionX.setText("X coordinate: " + i.getX());
            intersectionY.setText("Y coordinate: " + i.getY());
            intersectionWidth.setText("Width: " + i.getWidth() + " meters");
            intersectionHeight.setText("Height: " + i.getHeight() + " meters");
            setVisibleIntersectionStats(true);
        } else if (selected instanceof Buildings b) {
            buildingWidth.setText("Building Width: " + b.getWidth() + " meters");
            buildingLength.setText("Building Length: " + b.getLength() + " meters");
            setVisibleBuildingStats(true);
        }
        revalidate();
        repaint();
    }

    /**
    * Hides all specific statistics related to roads, vehicles, intersections, and buildings
    */
    private void hideAllSpecificStats() {
        setVisibleRoadStats(false);
        setVisibleVehicleStats(false);
        setVisibleIntersectionStats(false);
        setVisibleBuildingStats(false);
    }

    /**
    * Sets the visibility of general simulation statistics such as average distance, travel time, fuel consumption, etc
    *
    * @param visible true to show the statistics, false to hide them
    */
    private void setVisibleOtherStats(boolean visible){
        averageDistanceLabel.setVisible(visible);
        averageTravelTimeLabel.setVisible(visible);
        fuelConsumptionLabel.setVisible(visible);
        averageSpeedLabel.setVisible(visible);
        averageWaitLabel.setVisible(visible);
        trafficJamLabel.setVisible(visible);
        roadTraversalTimeLabel.setVisible(visible);
    }

    /**
    * Sets the visibility of road-specific statistics labels
    *
    * @param visible true to show the road statistics, false to hide them
    */
    private void setVisibleRoadStats(boolean visible) {
        roadId.setVisible(visible);
        roadName.setVisible(visible);
        roadMaxSpeed.setVisible(visible);
        roadNumLanes.setVisible(visible);
        roadLength.setVisible(visible);
    }

    /**
    * Sets the visibility of vehicle-specific statistics labels
    *
    * @param visible true to show the vehicle statistics, false to hide them
    */
    private void setVisibleVehicleStats(boolean visible) {
        speed.setVisible(visible);
        width.setVisible(visible);
        traveledDistance.setVisible(visible);
        maxSpeed.setVisible(visible);
        accelerationSpeed.setVisible(visible);
    }

    /**
     * Sets the visibility of intersection-specific statistics labels
     *
     * @param visible true to show the intersection statistics, false to hide them
     */
    private void setVisibleIntersectionStats(boolean visible) {
        intersectionId.setVisible(visible);
        intersectionName.setVisible(visible);
        intersectionX.setVisible(visible);
        intersectionY.setVisible(visible);
        intersectionWidth.setVisible(visible);
        intersectionHeight.setVisible(visible);
    }

    /**
     * Sets the visibility of building-specific statistics labels
     *
     * @param visible true to show the building statistics, false to hide them
     */
    private void setVisibleBuildingStats(boolean visible) {
        buildingWidth.setVisible(visible);
        buildingLength.setVisible(visible);
    }

    /**
    * Adds a new road to the editor at coordinates (0, 0) and repaints the map panel if present
    */
    private void addRoad() {
        selectorEditor.setEditorType(SELECTABLE.ROAD);
        selectorEditor.addItem(0, 0);
        if (mapPanel != null) mapPanel.repaint();
    }

    /**
    * Removes the currently selected item from the editor, if any is selected, and repaints the panel
    */
    private void remove() {
        if (selectorEditor.isSelected()) {
            selectorEditor.delete(selectorEditor.getSelectedItem(), selectorEditor.getTypeSelected());
            repaint();
        }
    }

    /**
    * Adds a new building to the editor at coordinates (0, 0)
    */
    private void addBuilding() {
        selectorEditor.setEditorType(SELECTABLE.BUILDING);
        selectorEditor.addItem(0, 0);
    }

    /**
    * Saves the current city map to a file using object serialization
    */
    private void saveMap() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("map.sav"))) {
            oos.writeObject(selectorEditor.getCity());
            System.out.println("Map saved to map.sav");
        } catch (IOException e) {
            System.err.println("Error saving: " + e.getMessage());
        }
        repaint();
    }

    /**
     * Wraps this panel in a scroll pane
     *
     * @return a JScrollPane containing this panel
     */
    public JScrollPane getScrollPane() {
        if (scrollPane == null) {
            scrollPane = new JScrollPane(this);
            scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        }
        return scrollPane;
    }

    public Statistics getStatistics() {
        return statistics;
    }

    public void setMapPanel(MapPanel mapPanel) {
        this.mapPanel = mapPanel;
    }

    /**
     * Updates the visibility of statistics panels based on the selected category from the dropdown menu
     */
    private void updateStatsVisibilityByCategory() {
        hideAllSpecificStats();
    
        String selected = (String) options.getSelectedItem();
        if (selected == null) return;
    
        switch (selected) {
            case "Road statistics" :
                setVisibleOtherStats(false);
                totalRoads.setVisible(true);
                totalVehicles.setVisible(false);
                totalBuildings.setVisible(false);
                totalIntersections.setVisible(false);
                break;

            case "Vehicles statistics" :
                setVisibleOtherStats(false);
                totalRoads.setVisible(false);
                totalVehicles.setVisible(true);
                totalBuildings.setVisible(false);
                totalIntersections.setVisible(false);
                break;

            case "Buildings statistics" : 
                setVisibleOtherStats(false);
                totalRoads.setVisible(false);
                totalVehicles.setVisible(false);
                totalBuildings.setVisible(true);
                totalIntersections.setVisible(false);
                break;

            case "Intersections statistics" : 
                setVisibleOtherStats(false);
                totalRoads.setVisible(false);
                totalVehicles.setVisible(false);
                totalBuildings.setVisible(false);
                totalIntersections.setVisible(true);
                break;
                
            case "Other" :
                setVisibleOtherStats(true);
                totalRoads.setVisible(false);
                totalVehicles.setVisible(false);
                totalBuildings.setVisible(false);
                totalIntersections.setVisible(false);
                break;
        }
    
        revalidate();
        repaint();
    }
}
