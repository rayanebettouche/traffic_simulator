package controller;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

import model.CityMap;
import model.TraficManager;
import model.Intersection;
import model.Path;
import model.Road;
import model.Selectable;
import model.Vehicules.Vehicles;
import view.IntersectionView;
import view.RoadView;

public class Selector {
    private CityMap city; // The city map being managed
    private boolean canSelect = true; // Flag to allow selection
    private boolean isSelected = false; // Indicates if an item is selected

    public enum SELECTABLE { // Types of selectable items
        ROAD,
        INTERSECTION,
        VEHICLES,
		TRAFFICLIGHT,
        BUILDING
    };

    private SELECTABLE typeSelected; // Type of the currently selected item
    private boolean multiSelection; // Flag for multi-selection
    private boolean isMultiSelection = false; // Indicates if multiple items are selected
    private List<Selectable> selectedItems ; // List of selected items



    private TraficManager m;

    // Constructor for the Selector class
    public Selector(CityMap city) {
        this.city = city; // Initialize the city map
        selectedItems = new ArrayList<>();
        m = new TraficManager();
    }

    // Creates a mouse listener for a given component
    public MouseAdapter createMouseListener(JComponent component) {
        return new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { // Handle mouse clicks
                if (!canSelect) return; // Exit if selection is not allowed

                if (component instanceof RoadView) { // Handle RoadView
                    RoadView roadView = (RoadView) component;
                    Selectable roadModel = roadView.getRoad();
                    handleSelectable(roadModel, SELECTABLE.ROAD);
                } 
                else if (component instanceof IntersectionView) { // Handle IntersectionView
                    IntersectionView intersectionView = (IntersectionView) component;
                    Selectable intersectionModel = intersectionView.getIntersection();
                    handleSelectable(intersectionModel, SELECTABLE.INTERSECTION);
                }
                /*
                else if (component instanceof VehicleView) { // Uncomment if VehicleView is implemented
                    VehicleView vehicleView = (VehicleView) component;
                    Selectable vehicleModel = vehicleView.getVehicle();
                    handleSelectable(vehicleModel, SELECTABLE.VEHICLES);
                }
                */
				/*
                else if (component instanceof TrafficLightView) { // Uncomment if TrafficLightView is implemented
                    TrafficLightView trafficLightView = (TrafficLightView) component;
                    Selectable trafficLightModel = trafficLightView.getTrafficLight();
                    handleSelectable(vehicleModel, SELECTABLE.TRAFFICLIGHT);
                }
                */
                else {
                    deselect(); // Deselect if not a selectable component
                }
            }
        };
    }

    // Deselects all selected items
    public void deselect() {
        for (Selectable item : selectedItems) {
            item.deselect(); // Deselect each item
        }
        selectedItems.clear(); // Clear the list of selected items
        typeSelected = null; // Reset selected type
        isSelected = false; // Reset selection flag
    }

    // Handles the selection of a selectable item
    private void handleSelectable(Selectable selectable, SELECTABLE type) {
        if (selectable == null) return; // Exit if null

        if (isSelected && !multiSelection || isMultiSelection) {
            deselect(); // Deselect if already selected
            isMultiSelection = false; // Reset multi-selection flag
        }
        else if (isSelected && multiSelection) {
            // Handle specific logic for intersections
            if (type == typeSelected && type == SELECTABLE.INTERSECTION && selectedItems.size() == 1 && !selectedItems.get(0).equals(selectable)) {
                Intersection start = ((IntersectionView) selectedItems.get(0)).getIntersection();
                Intersection end = ((IntersectionView) selectable).getIntersection();
                Path path = m.getShortestPath(start, end); // Find roads between intersections
                selectedItems.addAll(path.getPath()); // Add found roads
                isMultiSelection = true; // Set multi-selection flag
            }
            else {
                deselect(); // Deselect if conditions are not met
            }
        }
        System.out.println("Selected item: " + selectable); // Log selected item
        selectedItems.add(selectable); // Add to selected items
        isSelected = true; // Set selection flag
        typeSelected = type; // Set type of selected item
    }

    // Enables or disables multiple selection
    public void setMultipleSelection(boolean multiSelection) {
        this.multiSelection = multiSelection; // Set multi-selection flag
    }

	public List<Selectable> getSelectedItems(){
		return selectedItems;
	}
}
