package controller;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JComponent;

import model.CityMap;
import model.Intersection;
import model.Road;
import model.Selectable;
import model.TraficManager;
import model.Vehicules.Vehicles;
import view.IntersectionView;
import view.RoadView;

public class Selector {
    private CityMap city;

    private boolean canSelect = true;
    private boolean isSelected = false;

    private enum SELECTABLE {
        ROAD,
        INTERSECTION,
        VEHICLES,
    };

    private SELECTABLE typeSelected;
    private boolean multiSelection;
    private boolean isMultiSelection = false;

    private List<Selectable> selectedItems;

    public Selector(CityMap city) {
        this.city = city;
    }

    public MouseAdapter createMouseListener(JComponent component) {
        return new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!canSelect) {
                    return;
                }
                if (component instanceof RoadView) {
                    RoadView roadView = (RoadView) component;
                    Selectable roadModel = roadView.getRoad();
                    handleSelectable(roadModel, SELECTABLE.ROAD);
                } 
                else if (component instanceof IntersectionView) {
                    IntersectionView intersectionView = (IntersectionView) component;
                    Selectable intersectionModel = intersectionView.getIntersection();
                    handleSelectable(intersectionModel, SELECTABLE.INTERSECTION);
                }
                else if (component instanceof VehicleView) {
                    VehicleView vehicleView = (VehicleView) component;
                    Selectable vehicleModel = vehicleView.getVehicle();
                    handleSelectable(vehicleModel, SELECTABLE.VEHICLES);
                }
                else{
                    deselect();
                }
            }
        };
    }

    public void deselect() {
        for (Selectable item : selectedItems) {
            item.deselect();
        }
        selectedItems.clear();
        typeSelected = null;
        isSelected = false;
    }

    private void handleSelectable(Selectable selectable, SELECTABLE type) {
        if (selectable == null) {
            return;
        }
        if (isSelected && !multiSelection || isMultiSelection) {
            deselect();
            isMultiSelection = false;
        }
        else if (isSelected && multiSelection) {
            if (type == typeSelected && type == SELECTABLE.INTERSECTION && selectedItems.size() == 1 && !selectedItems.get(0).equals(selectable)) {
                Intersection start = ((IntersectionView) selectedItems.get(0)).getIntersection();
                Intersection end = ((IntersectionView) selectable).getIntersection();
                List<Road> roads = dijkstra(start.getIncomingRoads().get(0), end.getOutgoingRoads().get(0));
                selectedItems.addAll(roads);
                isMultiSelection = true;
            }
            else {
                deselect();
            }
        }
        System.out.println("Élément sélectionné : " + selectable);
        selectedItems.add(selectable);
        isSelected = true;
        typeSelected = type;
    }

    public void setMultipleSelection(boolean multiSelection) {
        this.multiSelection = multiSelection;
    }
}
