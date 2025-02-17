package model;

import model.Vehicules.Vehicles;
import java.util.List;
import java.util.ArrayList;

/**
 * Manages traffic simulation, including vehicles, roads, intersections, and
 * traffic lights.
 */
public class TraficManager {
    private List<Vehicles> vehicles; // List of all vehicles in the simulation
    private List<Road> roads; // List of all roads in the simulation
    private List<Intersection> intersections; // List of all intersections
    private List<TrafficLight> trafficLights; // List of all traffic lights

    /**
     * Default constructor initializing empty lists.
     */
    public TraficManager() {
        this.vehicles = new ArrayList<>();
        this.roads = new ArrayList<>();
        this.intersections = new ArrayList<>();
        this.trafficLights = new ArrayList<>();
    }

    /**
     * Constructor initializing with provided lists of vehicles, roads,
     * intersections, and traffic lights.
     * 
     * @param vehicles      List of vehicles
     * @param roads         List of roads
     * @param intersections List of intersections
     * @param trafficLights List of traffic lights
     */
    public TraficManager(List<Vehicles> vehicles, List<Road> roads, List<Intersection> intersections,
            List<TrafficLight> trafficLights) {
        this.vehicles = vehicles;
        this.roads = roads;
        this.intersections = intersections;
        this.trafficLights = trafficLights;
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

    public List<TrafficLight> getTrafficLights() {
        return trafficLights;
    }

    /**
     * Adds a vehicle to the traffic simulation.
     * 
     * @param vehicle The vehicle to be added
     */
    public void addVehicle(Vehicles vehicle) {
        vehicles.add(vehicle);
    }

    /**
     * Adds a traffic light to the simulation.
     * 
     * @param light The traffic light to be added
     */
    public void addTrafficLight(TrafficLight light) {
        trafficLights.add(light);
    }

    /**
     * Updates the movement of all vehicles, considering traffic light conditions.
     * Vehicles will stop if they encounter a red light at an intersection.
     */
    public void updateVehicle() {
        for (Vehicles vehicle : vehicles) {
            Road currentRoad = vehicle.getCurrentRoad();

            // Check if there's a traffic light at the end of the road
            TrafficLight trafficLight = currentRoad.getTrafficLight();

            if (trafficLight != null && vehicle.distanceToStopIntersection() <= 10) {
                if (trafficLight.getCurrentState() == TrafficLight.LightState.RED) {
                    vehicle.stop(); // Stop the vehicle at red light
                } else {
                    vehicle.roll(); // Move the vehicle if light is green or yellow
                }
            } else {
                vehicle.roll(); // Move normally if no traffic light is found
            }
        }
    }

}
