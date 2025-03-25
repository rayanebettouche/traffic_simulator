package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.BorderLayout;
import java.awt.Font;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import model.CityMap;
import model.Statistics;
import controller.SelectorEditor;
import controller.Selector.SELECTABLE;

/**
 * Class for the statistics view of the traffic
 */
class StatisticsPanel extends JPanel {

    private Statistics statistics;
    private JLabel averageDistanceLabel;
    private JLabel averageTravelTimeLabel;
    private JLabel fuelConsumptionLabel;
    private JLabel averageSpeedLabel;
    private JLabel averageWaitLabel;
    private JLabel trafficJamLabel;
    private JLabel roadTraversalTimeLabel;
    private JScrollPane scrollPane;
    private JButton addRoadButton;
    private JButton removeButton;
    private JButton addBuildingButton;
    private JButton saveMapButton;
    private JButton deselectButton;
    private SelectorEditor selectorEditor;
    private CityMap citymap;


    /**
     * Constructs a StatisticsPanel with the given statistics
     *
     * @param statistics statistics model containing the stats to display
     */
    public StatisticsPanel(Statistics statistics, CityMap citymap) {
        super();
        this.statistics = statistics;
        this.citymap = citymap;
        this.selectorEditor = new SelectorEditor(citymap);

        setBackground(new Color(45, 59, 80));

        // Title label
        JLabel title = new JLabel("Statistics");
        title.setFont(new Font("Arial", Font.BOLD, 40));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);
        title.setBorder(new EmptyBorder(10, 20, 20, 10));
        setLayout(new BorderLayout());
        add(title, BorderLayout.NORTH);

        // Panel for statistics labels
        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setBorder(new EmptyBorder(10, 20, 20, 10));
        statsPanel.setBackground(new Color(52, 73, 95));

        // Initialize labels with padding
        averageDistanceLabel = createStyledLabel();
        averageTravelTimeLabel = createStyledLabel();
        fuelConsumptionLabel = createStyledLabel();
        averageSpeedLabel = createStyledLabel();
        averageWaitLabel = createStyledLabel();
        trafficJamLabel = createStyledLabel();
        roadTraversalTimeLabel = createStyledLabel();

        // Add labels to the statPanel
        statsPanel.add(averageDistanceLabel);
        statsPanel.add(averageTravelTimeLabel);
        statsPanel.add(fuelConsumptionLabel);
        statsPanel.add(averageSpeedLabel);
        statsPanel.add(averageWaitLabel);
        statsPanel.add(trafficJamLabel);
        statsPanel.add(roadTraversalTimeLabel);

        // Add map edit buttons to statsPanel
        addRoadButton = new JButton("Add Road");
        removeButton = new JButton("Remove");
        addBuildingButton = new JButton("Add Building");
        deselectButton = new JButton("Deselect");
        saveMapButton = new JButton("Save Map");

        // Makes the buttons visible or not based on editor mode
        addRoadButton.setVisible(selectorEditor.getEditorMode());
        removeButton.setVisible(selectorEditor.getEditorMode());
        addBuildingButton.setVisible(selectorEditor.getEditorMode());
        deselectButton.setVisible(selectorEditor.getEditorMode());
        saveMapButton.setVisible(selectorEditor.getEditorMode());

        // Add the actions when clicked
        addRoadButton.addActionListener(e -> addRoad());
        removeButton.addActionListener(e -> remove());
        addBuildingButton.addActionListener(e -> addBuilding());
        deselectButton.addActionListener(e -> selectorEditor.deselect());
        saveMapButton.addActionListener(e -> saveMap());
        
        // Add buttons in the statsPanel
        statsPanel.add(addRoadButton);
        statsPanel.add(removeButton);
        statsPanel.add(addBuildingButton);
        statsPanel.add(deselectButton);
        statsPanel.add(saveMapButton);

        add(statsPanel, BorderLayout.CENTER);

        // Panel to place buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS)); // Vertical layout
        buttonPanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        buttonPanel.setBackground(new Color(45, 59, 80));

        // Button to toggle editor mode
        JButton editButton = new JButton("Map Edit");
        editButton.setFont(new Font("Arial", Font.BOLD, 15));
        editButton.setPreferredSize(new Dimension(200, 40));
        editButton.setMaximumSize(new Dimension(200, 40));
        editButton.setBackground(Color.YELLOW);
        editButton.setForeground(Color.BLACK);
        editButton.addActionListener(e -> toggleEditMode());
        
        // Button to return to the menu
        JButton menuButton = new JButton("Menu");
        menuButton.setFont(new Font("Arial", Font.BOLD, 15));
        menuButton.setPreferredSize(new Dimension(200, 20));
        menuButton.setMaximumSize(new Dimension(200, 20));
        menuButton.setBackground(Color.YELLOW);
        menuButton.setForeground(Color.BLACK);
        menuButton.addActionListener(e -> returnToMenu());

        // Add edit and menu button in button panel
        buttonPanel.add(editButton);
        buttonPanel.add(menuButton);

        // Add buttonPanel 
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
            topFrame.setContentPane(new WelcomePanel(citymap));
            topFrame.revalidate();
            topFrame.repaint();
        }
    }

    /**
     * To switch between editormode = true / editormode = false
     */
    private void toggleEditMode() {
        selectorEditor.toggleEditorMode();
        addRoadButton.setVisible(selectorEditor.getEditorMode());
        removeButton.setVisible(selectorEditor.getEditorMode());
        addBuildingButton.setVisible(selectorEditor.getEditorMode());
        deselectButton.setVisible(selectorEditor.getEditorMode());
        saveMapButton.setVisible(selectorEditor.getEditorMode());
        System.out.println(selectorEditor.getEditorMode());
        revalidate();
        repaint();
    }


    /**
     * Add road in editor mode
     */
    private void addRoad(){
        selectorEditor.setEditorType(SELECTABLE.ROAD); // add type road
        selectorEditor.addItem(0, 0); // default coordinates
    }

    /**
     * Remove selected items in editor mode
     */
    private void remove(){
        if (selectorEditor.isSelected()) {
            selectorEditor.delete(selectorEditor.getSelectedItem(), selectorEditor.getTypeSelected());
            repaint();
        } else {
            System.out.println("nothing to delete");
        }
    }

    /**
     * Add building in editor mode
     */
    private void addBuilding(){
        selectorEditor.setEditorType(SELECTABLE.BUILDING); // add type building
        selectorEditor.addItem(0, 0); // default coordinates
    }

    private void saveMap(){
        String filename = "map.sav";  // save file

    // save map in editor mode
    try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
        oos.writeObject(selectorEditor.getCity());
        System.out.println("saved in " + filename);
    } catch (IOException e) {
        System.out.println("error :  " + e.getMessage());
    }

    // load map in editor mode
    try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
        CityMap loadedCity = (CityMap) ois.readObject();
        selectorEditor.setCity(loadedCity);
        System.out.println("map loaded");
    } catch (IOException | ClassNotFoundException e) {
        System.out.println("error : " + e.getMessage());
    }

    // refresh display
    repaint();
    }
}