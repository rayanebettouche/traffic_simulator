package model;

import model.Vehicules.Vehicles;
import java.util.*;

/**
 * Manages traffic simulation, including vehicles, roads, intersections, and
 * traffic lights.
 */
public class TraficManager {
    private List<Vehicles> vehicles; // List of all vehicles in the simulation
    private List<Road> roads; // List of all roads in the simulation
    private List<Intersection> intersections; // List of all intersections
    private List<TrafficLight> trafficLights; // List of all traffic lights
    private Map<Vehicles, List<Intersection>> vehicleDestinations; // Assigned destinations for vehicles

    /**
     * Default constructor initializing empty lists.
     */
    public TraficManager() {
        this.vehicles = new ArrayList<>();
        this.roads = new ArrayList<>();
        this.intersections = new ArrayList<>();
        this.trafficLights = new ArrayList<>();
        this.vehicleDestinations = new HashMap<>();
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
        this.vehicleDestinations = new HashMap<>();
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
     * Assigns a new task (list of destinations) to idle vehicles.
     */
    public void assignTasksToIdleVehicles(int n) {
        for (Vehicles vehicle : vehicles) {
            if (!vehicleDestinations.containsKey(vehicle) || vehicleDestinations.get(vehicle).isEmpty()) {
                List<Intersection> destinations = selectRandomIntersections(n);
                vehicleDestinations.put(vehicle, destinations);
                planRoute(vehicle, destinations);
            }
        }
    }

    /**
     * Selects `n` intersections based on weighted probability.
     * 
     * @param n The number of intersections to select
     * @return List of selected intersections
     */
    private List<Intersection> selectRandomIntersections(int n) {
        List<Intersection> selectedIntersections = new ArrayList<>();
        Random rand = new Random();

        while (selectedIntersections.size() < n) {
            Intersection chosen = weightedRandomIntersection(rand);
            if (!selectedIntersections.contains(chosen)) {
                selectedIntersections.add(chosen);
            }
        }
        return selectedIntersections;
    }

    /**
     * Selects an intersection with weighted probability.
     * 
     * @param rand Random generator
     * @return Selected intersection
     */
    private Intersection weightedRandomIntersection(Random rand) {
        int totalWeight = intersections.stream().mapToInt(Intersection::getWeight).sum();
        int randomValue = rand.nextInt(totalWeight);
        int sum = 0;
        for (Intersection intersection : intersections) {
            sum += intersection.getWeight();
            if (randomValue < sum) {
                return intersection;
            }
        }
        return intersections.get(0); // Fallback
    }

    /**
     * Plans a route for the vehicle to visit all selected destinations efficiently.
     * Uses a shortest path approach.
     * 
     * @param vehicle      The vehicle that needs a route
     * @param destinations The list of intersections to visit
     */
    private void planRoute(Vehicles vehicle, List<Intersection> destinations) {
        PriorityQueue<Intersection> queue = new PriorityQueue<>(Comparator.comparingInt(destinations::indexOf));
        queue.addAll(destinations);
        List<Road> shortestPath = findOptimalPath(vehicle.getCurrentRoad().getEndIntersection(), queue);
        vehicle.setPath(new Path(shortestPath)); // Assign path to vehicle
    }

    /**
     * Finds the shortest path between intersections using Dijkstra’s Algorithm.
     * 
     * @param start     The starting intersection
     * @param waypoints The destinations to reach
     * @return List of roads forming the shortest path
     */
    private List<Road> findOptimalPath(Intersection start, PriorityQueue<Intersection> waypoints) {
        List<Road> optimalPath = new ArrayList<>();
        Intersection current = start;

        while (!waypoints.isEmpty()) {
            Intersection next = waypoints.poll();
            List<Road> pathToNext = dijkstra(current, next);
            optimalPath.addAll(pathToNext);
            current = next;
        }

        return optimalPath;
    }

    /**
     * Implements Dijkstra’s Algorithm to find the shortest path between two
     * intersections.
     * 
     * @param start The starting intersection
     * @param end   The target intersection
     * @return List of roads forming the shortest path
     */
    private List<Road> dijkstra(Intersection start, Intersection end) {
        Map<Intersection, Road> shortestPathTree = new HashMap<>();
        Map<Intersection, Integer> distances = new HashMap<>();
        PriorityQueue<Intersection> pq = new PriorityQueue<>(Comparator.comparingInt(distances::get));

        for (Intersection intersection : intersections) {
            distances.put(intersection, Integer.MAX_VALUE);
        }
        distances.put(start, 0);
        pq.add(start);

        while (!pq.isEmpty()) {
            Intersection current = pq.poll();
            if (current.equals(end))
                break;

            for (Road road : current.getOutgoingRoads()) {
                Intersection neighbor = road.getEndIntersection();
                int newDist = distances.get(current) + road.getLength();
                if (newDist < distances.get(neighbor)) {
                    distances.put(neighbor, newDist);
                    shortestPathTree.put(neighbor, road);
                    pq.add(neighbor);
                }
            }
        }

        // Reconstruct shortest path
        List<Road> path = new ArrayList<>();
        Intersection step = end;
        while (shortestPathTree.containsKey(step)) {
            path.add(0, shortestPathTree.get(step));
            step = shortestPathTree.get(step).getStartIntersection();
        }
        return path;
    }

    /**
     * Updates vehicle movement, handling traffic lights and reassigning tasks when
     * needed.
     */
    public void updateVehicle() {
        for (Vehicles vehicle : vehicles) {
            Road currentRoad = vehicle.getCurrentRoad();
            Intersection intersection = currentRoad.getEndIntersection();

            // Check if vehicle is near a traffic light
            TrafficLight trafficLight = currentRoad.getTrafficLight();

            if (vehicle.distanceToStopIntersection() <= 5) {
                intersection.addWaitingCar(vehicle);

                if (trafficLight != null && trafficLight.getCurrentState() == TrafficLight.LightState.RED) {
                    vehicle.stop();
                } else {
                    intersection.handlePriority();
                }
            } else {
                vehicle.roll();
            }

            // Assign new tasks if vehicle has reached all destinations
            if (vehicle.isEndOfPath()) {
                assignTasksToIdleVehicles(3);
            }
        }
    }
}
