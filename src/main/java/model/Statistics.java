package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Class for the statistics model of the traffic
 */
public class Statistics {

    /** Total distance travel of all vehicles */
    private double totalTravelDistance;

    /** Total travel time of all vehicles */
    private double totalTravelTime;

    /** Total fuel consumption of all vehicles */
    private double totalFuelConsumption;

    /** Total waiting time of all vehicles at traffic lights */
    private double totalWaitingTime;

    /** Number of vehicles that have waited at traffic lights */
    private int vehiclesAtTrafficLights;

    /** Average distance travel of all vehicles */
    private double averageTravelDistance;

    /** Average travel time of all vehicles */
    private double averageTravelTime;

    /** Average fuel consumption of all vehicles */
    private double averageFuelConsumption;

    /** Average waiting time of all vehicles at traffic lights */
    private double averageWaitingTime;

    /** Number of total vehicles on screen */
    private int totalVehicles;

    /** Mapping of road names to their respective traversal times */
    private Map<String, Double> roadTraversalTimes;

    /** List of roads experiencing traffic jam */
    private List<String> roadTrafficJam;
    
    /** List of traffic overtime */
    private List<Integer> trafficOverTime;

    /** Number of total buildings */
    private int totalBuildings;
    
    /** Number of total roads */
    private int totalRoads;

    /** Number of total intersections */
    private int totalIntersections;

    Random random = new Random();



    /**
     * Statistics constructor
     */
    public Statistics(CityMap cityMap) {
        this.totalTravelDistance = 0;
        this.totalTravelTime = 0;
        this.totalFuelConsumption = 0;
        this.totalWaitingTime = 0;
        this.vehiclesAtTrafficLights = 0;
        this.averageTravelDistance = 0;
        this.averageTravelTime = 0;
        this.averageFuelConsumption = 0;
        this.averageWaitingTime = 0;
        this.roadTraversalTimes = new HashMap<>();
        this.roadTrafficJam = new ArrayList<>();
        this.trafficOverTime = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            trafficOverTime.add(5 + random.nextInt(20)); 
        }
        this.totalVehicles = cityMap.getVehicles().size();
        this.totalBuildings = cityMap.getResidences().size();
        this.totalRoads = cityMap.getRoads().size();
        this.totalIntersections = cityMap.getIntersections().size();
    }

    /**
     * Updates the total distance traveled by all vehicles
     * 
     * @param distance distance to add
     */
    public void addTravelDistance(double distance) {
        totalTravelDistance += distance;
    }

    /**
     * Updates the total travel time of all vehicles
     * 
     * @param time time to add
     */
    public void addTravelTime(double time) {
        totalTravelTime += time;
    }

    /**
     * Updates the estimated fuel consumption of all vehicles
     * 
     * @param fuelConsumption amount of fuel consumed to add
     */
    public void addFuelConsumption(double fuelConsumption) {
        totalFuelConsumption += fuelConsumption;
    }
    
    /**
     * Updates the total waiting time of vehicles at traffic lights
     * 
     * @param waitingTime waiting time to add
     */
    public void addWaitingTime(double waitingTime) {
        totalWaitingTime += waitingTime;
        vehiclesAtTrafficLights++;
    }

    /**
     * Updates the travel time for a specific road
     * 
     * @param roadName name of the road
     * @param traversalTime time taken to traverse the road
     */
    public void updateRoadTraversalTime(String roadName, double traversalTime) {
        roadTraversalTimes.put(roadName, traversalTime);
    }

    /**
     * Updates the TrafficJam list
     * 
     * @param roadName name of the road
     */
    public void updateRoadTrafficJam(String roadName) {
        if (!roadTrafficJam.contains(roadName)) {
            roadTrafficJam.add(roadName);
        }
    }

    /**
     * Calculates and returns the average waiting time at traffic lights
     * 
     * @return average waiting time per vehicle or 0 if no vehicles have waited
     */
    public double getAverageWaitingTime() {
        if (vehiclesAtTrafficLights == 0){
            return 0;
        }
        else {
            return totalWaitingTime / vehiclesAtTrafficLights;
        }
    }

    /**
     * Getter total distance travel
     * 
     * @return total distance traveled
     */
    public double getTotalTravelDistance() {
        return totalTravelDistance;
    }

    /**
     * Getter total travel time
     * 
     * @return total travel time per vehicle or 0 if no travel time is recorded
     */
    public double getTotalTravelTime() {
        return totalTravelTime;
    }

    /**
     * Getter total fuel consumption
     * 
     * @return total fuel consumption
     */
    public double getTotalFuelConsumption() {
        return totalFuelConsumption;
    }

     /**
     * Calculates and returns the average travel distance
     * 
     * @return average travel distance per vehicle or 0 if no vehicles
     */
    public double getAverageTravelDistance() {
        if (totalVehicles == 0){
            return 0;
        }
        else {
            return totalTravelDistance / totalVehicles;
        }
    }

     /**
     * Calculates and returns the average travel time of vehicles
     * 
     * @return average travel time per vehicle or 0 if no vehicles
     */
    public double getAverageTravelTime() {
        if (totalVehicles == 0){
            return 0;
        }
        else {
            return totalTravelTime / totalVehicles;
        }
    }

     /**
     * Calculates and returns the average fuel consumption
     * 
     * @return average fuel consumption per vehicle or 0 if no vehicles
     */
    public double getAverageFuelConsumption() {
        if (totalVehicles == 0){
            return 0;
        }
        else {
            return totalFuelConsumption / totalVehicles;
        }
    }

    /**
     * Getter road travel time
     * 
     * @param roadName name of the road
     * @return travel time or 0 if the road is not recorded
     */
    public double getRoadTravelTime(int roadId) {
        return roadTraversalTimes.getOrDefault(roadId, 0.0);
    }

    /**
     * Getter list of traffic jam roads
     * 
     * @return list of road names experiencing traffic jam
     */
    public List<String> getTrafficJamRoads() {
        return roadTrafficJam;
    }

    /**
     * Calculates and returns the average speed of vehicles
     * 
     * @return average speed or 0 if no travel time is recorded
     */
    public double getAverageSpeed() {
        if (totalTravelTime == 0){
            return 0;
        }
        else {
            return totalTravelDistance / totalTravelTime;
        }
    }

    /**
     * Displays a summary of the current traffic statistics
     */
    public void printStatistics() {
        System.out.println("Average Waiting Time at Traffic Lights: " + averageWaitingTime);
        System.out.println("Average Distance Traveled: " + averageTravelDistance);
        System.out.println("Average Travel Time: " + averageTravelTime);
        System.out.println("Average Fuel Consumption: " + averageFuelConsumption);
        System.out.println("Average Speed: " + getAverageSpeed());
        System.out.println("Road Traversal Times:");
        for (Map.Entry<String, Double> entry : roadTraversalTimes.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
        System.out.println("Traffic Jam Roads:");
        for (String road : roadTrafficJam) {
            System.out.println(road);
        }
    }

    public int getTotalVehicles() {
        return totalVehicles;
    }

    public void trafficVehicleData(int currentVehicleCount) {
        trafficOverTime.add(currentVehicleCount);
    }

    public List<Integer> getTrafficOverTime() {
        return trafficOverTime;
    }

    public int getTotalBuildings() {
        return totalBuildings;
    }

    public int getTotalIntersections() {
        return totalIntersections;
    }

    public int getTotalRoads() {
        return totalRoads;
    }
}
