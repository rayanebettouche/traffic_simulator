package controller;

import java.awt.Color;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

import model.Buildings;
import model.CityMap;
import model.TraficManager;
import model.Intersection;
import model.Lane;
import model.Path;
import model.Residences;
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
        BUILDING,
        LANE
    };

    private SELECTABLE typeSelected; // Type of the currently selected item
    private boolean multiSelection; // Flag for multi-selection
    private boolean isMultiSelection = false; // Indicates if multiple items are selected
    private List<Selectable> selectedItems; // List of selected items


    // Constructor for the Selector class
    public Selector(CityMap city) {
        this.city = city; // Initialize the city map
        selectedItems = new ArrayList<>();
    }

    public void handleselction(int x, int y) {
        if (!canSelect)
            return;
        System.out.println("coordonne de la souris " + x + " y " + y);
        for (Intersection intersection : city.getIntersections()) {
            Rectangle r = new Rectangle(intersection.getX(), intersection.getY(), intersection.getWidth(),
                    intersection.getHeight());
            if (r.contains(x, y)) {
                handleSelectable(intersection, SELECTABLE.INTERSECTION);
                intersection.select();
                multiSelection = true;
                return;
            }
        }
        for (Vehicles vehicles : city.getVehicles()) {
            Road road = vehicles.getCurrentRoad();
            if (road.isHorizontal()) {
                Rectangle r = new Rectangle((int) vehicles.getX(), (int) vehicles.getY(), (int) vehicles.getLength(),
                        (int) vehicles.getWidth());
                if (r.contains(x, y)) {
                    handleSelectable(vehicles, SELECTABLE.VEHICLES);
                    vehicles.select();
                    return;
                }
            } else {
                Rectangle r = new Rectangle((int) vehicles.getX(), (int) vehicles.getY(), (int) vehicles.getWidth(),
                        (int) vehicles.getLength());
                if (r.contains(x, y)) {
                    handleSelectable(vehicles, SELECTABLE.VEHICLES);
                    vehicles.select();
                    return;
                }
            }
        }
        for (Road road : city.getRoads()) {
            if (road.isHorizontal()) {
                Rectangle r = new Rectangle(road.getX(), road.getY(), road.getWidth(), road.getLength());
                if (r.contains(x, y)) {
                    handleSelectable(road, SELECTABLE.ROAD);
                    road.select();
                    return;
                }
            } else {
                Rectangle r = new Rectangle(road.getX(), road.getY(), road.getLength(), road.getWidth());
                if (r.contains(x, y)) {
                    handleSelectable(road, SELECTABLE.ROAD);
                    road.select();
                    return;
                }
            }
        }

        for (Residences residences : city.getResidences()) {
            Rectangle r = new Rectangle(residences.getX(), residences.getY(), residences.getWidth(),
                    residences.getHeight());
            if (r.contains(x, y)) {
                for (Buildings buildings : residences.getBuildings()) {
                    Rectangle r1 = new Rectangle((int) buildings.getX(), (int) buildings.getY(),
                            (int) buildings.getWidth(), (int) buildings.getLength());
                    if (r1.contains(x, y)) {
                        handleSelectable(buildings, SELECTABLE.BUILDING);
                        buildings.select();
                        return;
                    }
                }
            }
        }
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
        if (selectable == null)
            return; // Exit if null
        System.out.println("le type selctionne est " + type.name());

        if (isSelected && !multiSelection || isMultiSelection) {
            deselect(); // Deselect if already selected
            isMultiSelection = false; // Reset multi-selection flag
            System.out.println("je suis dans le cas ou isselcted !multi");
        } else if (isSelected && multiSelection) {
            // Handle specific logic for intersections
            if (type == typeSelected && type == SELECTABLE.INTERSECTION && selectedItems.size() == 1
                    && !selectedItems.get(0).equals(selectable)) {
                System.out.println("je suis dans le cas ou deux intersections sont selctionne");
                Intersection start = (Intersection) selectedItems.get(0);
                Intersection end = (Intersection) selectable;
                Path path = Vehicles.getShortestPath(start, end, city.getIntersections()); // Find roads between
                                                                                           // intersections
                selectedItems.addAll(path.getPath()); // Add found roads


                isMultiSelection = true; // Set multi-selection flag
            } else {
                deselect(); // Deselect if conditions are not met
            }
        }
        System.out.println("Selected item: " + selectable); // Log selected item
        selectedItems.add(selectable); // Add to selected items
        for (Selectable s : selectedItems) {
            if(s instanceof Lane){
                Lane lane =(Lane)s;
                lane.select();
            }
            s.select();
        }
        isSelected = true; // Set selection flag
        typeSelected = type; // Set type of selected item
    }

    // Enables or disables multiple selection
    public void setMultipleSelection(boolean multiSelection) {
        this.multiSelection = multiSelection; // Set multi-selection flag
    }

    public List<Selectable> getSelectedItems() {
        return selectedItems;
    }

    public SELECTABLE getTypeSelected() {
        return typeSelected;
    }
    
}
