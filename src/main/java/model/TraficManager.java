package model;

import model.Vehicules.Vehicles;
import java.util.List;
import java.util.ArrayList;

public class TraficManager {
    private List<Vehicles> vehicles;
    private List<Road> roads;
    private List<Intersection> intersections;
    
    public TraficManager() {
        this.vehicles = new ArrayList<>();
        this.roads = new ArrayList<>();
        this.intersections = new ArrayList<>();
    }
    
    public TraficManager(List<Vehicles> vehicles, List<Road> roads, List<Intersection> intersections) {
        this.vehicles = vehicles;
        this.roads = roads;
        this.intersections = intersections;
    }
    
    // Getters
    public List<Vehicles> getVehicles() {
        return vehicles;
    }
    
    public List<Road> getRoads() {
        return roads;
    }
    
    public List<Intersection> getIntersections() {
        return intersections;
    }

    public void updateVehicle(){
        for (Vehicles vehicle : vehicles) {
            vehicle.roll();
        }
        updateIntersectionRules();
    }
    
    public void updateIntersectionRules() {
        for (Intersection intersection : intersections) {
            intersection.handlePriority();
        }
    }

}
