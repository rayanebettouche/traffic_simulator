package view;

import model.CityMap;

import javax.swing.*;
import java.awt.*;

/**
 * The panel for editing a city map
 * It provides buttons to add intersections, roads, buildings and save
 */
public class MapEditorPanel extends JPanel {
    private CityMap cityMap;

    /**
     * MapEditorPane constructor
     *
     * @param cityMap the city map to be edited
     */
    public MapEditorPanel(CityMap cityMap) {
        this.cityMap = cityMap;
        setLayout(new BorderLayout());

        // Header
        JLabel titleLabel = new JLabel("Map Editor", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        JPanel mapPanel = new JPanel();
        mapPanel.setBackground(Color.LIGHT_GRAY);
        add(mapPanel, BorderLayout.CENTER);

        // Controls Panel
        JPanel controlsPanel = new JPanel();
        controlsPanel.setLayout(new FlowLayout());
        
        JButton addIntersectionButton = new JButton("Add Intersection");
        JButton addRoadButton = new JButton("Add Road");
        JButton addBuildingButton = new JButton("Add Building");
        JButton saveButton = new JButton("Save");
        
        controlsPanel.add(addIntersectionButton);
        controlsPanel.add(addRoadButton);
        controlsPanel.add(addBuildingButton);
        controlsPanel.add(saveButton);
        
        add(controlsPanel, BorderLayout.SOUTH);
        
        addIntersectionButton.addActionListener(e -> addIntersection());
        addRoadButton.addActionListener(e -> addRoad());
        addBuildingButton.addActionListener(e -> addBuilding());
        saveButton.addActionListener(e -> saveChanges());
    }

    /**
     * Method of adding an intersection to the city map
     */
    private void addIntersection() {
        System.out.println("Add intersection");
    }

    /**
     * Method of adding a road to the city map
     */
    private void addRoad() {
        System.out.println("Add road");
    }

    /**
     * Method of adding a building to the city map
     */
    private void addBuilding() {
        System.out.println("Add building");
    }

    /**
     * Method of saving the modifications to the city map
     */
    private void saveChanges() {
        System.out.println("Save");
    }
}
