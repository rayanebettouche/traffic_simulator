package model;

import model.Vehicules.Vehicles;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.ArrayList;
import java.util.HashMap;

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
            Intersection intersection = currentRoad.getEndIntersection();

            // Check if there's a traffic light at the end of the road
            TrafficLight trafficLight = currentRoad.getTrafficLight();

            if ( vehicle.distanceToStopIntersection() <= 10) {  

                intersection.addWaitingcar(vehicle);
                
                if(trafficLight != null){
                    if (trafficLight.getCurrentState() == TrafficLight.LightState.RED) {
                        vehicle.stop(); // Stop the vehicle at red light
                    } else {
                        intersection.handlePriority();; // Move the vehicle if light is green or yellow
                    }
                }
                else{
                    intersection.handlePriority(); // Pass the intersection without light
                }
            } else {
                intersection.handlePriority();; // Move normally if no traffic light is found
            }
        }
    }

    private  void deepSearch(Road start, Road end, List<Road> path, List<List<Road>> allPaths){
        path.add(start);

        if (start.equals(end)){
            allPaths.add(new ArrayList<>(path));
        }
        else{
            for (Road road: start.getEndIntersection().getOutgoingRoads()){
                if (!path.contains(road)){
                    deepSearch(road, end, path, allPaths);
                }
            }
        }

        path.remove(path.size() - 1);
    }

    private List<List<Road>> findAllPaths(Point start, Point stop){
        List<List<Road>> allPaths = new ArrayList<>();
        deepSearch(start.getRoad(), stop.getRoad(), new ArrayList<>(), allPaths);
        return allPaths;
    }

    private Map<Road, Road> Dijkstra(Road start, Road end) {
        Map<Intersection, Double> distance = new HashMap<>();
        Map<Intersection, Road> previous = new HashMap<>();
        Map<Road, Road> pathMap = new HashMap<>();
        
        // Initialisation
        for (Intersection intersection : intersections) {
            distance.put(intersection, Double.MAX_VALUE);
        }
        distance.put(start.getStartIntersection(), 0.0);
        
        PriorityQueue<Intersection> queue = new PriorityQueue<>(
            (i1, i2) -> Double.compare(distance.get(i1), distance.get(i2))
        );
        queue.add(start.getStartIntersection());
        
        while (!queue.isEmpty()) {
            Intersection current = queue.poll();
            
            if (current.equals(end.getEndIntersection())) {
                break;
            }
            
            for (Road road : current.getOutgoingRoads()) {
                Intersection next = road.getEndIntersection();
                double newDist = distance.get(current) + road.getLength();
                
                if (newDist < distance.get(next)) {
                    distance.put(next, newDist);
                    previous.put(next, road);
                    pathMap.put(road, previous.get(current));
                    queue.add(next);
                }
            }
        }
        
        return pathMap;
    }

    private List<Road> reconstructPath(Map<Road, Road> pathMap, Road start, Road end) {
        List<Road> path = new ArrayList<>();
        Road current = end;
        
        while (current != null && !current.equals(start)) {
            path.add(0, current); 
            current = pathMap.get(current);
        }
        
        if (current != null) {
            path.add(0, start);
        }
        
        return path;
    }

    public Path createPath(Point start, Point stop) {
        Map<Road, Road> pathMap = Dijkstra(start.getRoad(), stop.getRoad());
        List<Road> path = reconstructPath(pathMap, start.getRoad(), stop.getRoad());
        return new Path(start, stop, path);
    }

    public Path createPath2(Point start, Point stop){
        List<List<Road>> allPaths = findAllPaths(start, stop);
        List<Road> path = allPaths.get(0);
        Path p = new Path(start, stop, path);
        return p;
    }

    public Path createPath3(Point start, Point stop) {
        List<List<Road>> allPaths = findAllPaths(start, stop);
        if (allPaths.isEmpty()) {
            return null;
        }
        // Select a random path between all the possible paths
        int randomIndex = (int) (Math.random() * allPaths.size());
        List<Road> randomPath = allPaths.get(randomIndex);
        return new Path(start, stop, randomPath);
    }

    /**
     * Creates a random point on a given road
     * @param road The road on which to create the point
     * @return A new Point with random position on the road
     */
    private Point createRandomPointOnRoad(Road road) {
        double randomPosition = Math.random(); // Random position between 0.0 and 1.0
        double x = road.getStartIntersection().getX() + 
                  randomPosition * (road.getEndIntersection().getX() - road.getStartIntersection().getX());
        double y = road.getStartIntersection().getY() + 
                  randomPosition * (road.getEndIntersection().getY() - road.getStartIntersection().getY());
        return new Point(1, x, y, road);
    }

    public Path createRandomPath(Point start, int maxSteps) {
        List<Road> randomPath = new ArrayList<>();
        Road currentRoad = start.getRoad();
        randomPath.add(currentRoad);
        
        for (int i = 0; i < maxSteps; i++) {
            Intersection currentIntersection = currentRoad.getEndIntersection();
            List<Road> possibleRoads = currentIntersection.getOutgoingRoads();
            
            if (possibleRoads.isEmpty()) {
                break;
            }
            
            // Select a random road among outgoing roads
            int randomIndex = (int) (Math.random() * possibleRoads.size());
            currentRoad = possibleRoads.get(randomIndex);
            randomPath.add(currentRoad);
        }
        
        // Get the last road of the path
        Road lastRoad = randomPath.get(randomPath.size() - 1);
        
        // Create end point using the utility function
        Point end = createRandomPointOnRoad(lastRoad);
        
        // Create final path with start point, end point and list of roads
        return new Path(start, end, randomPath);
    }

    /**
     * Finds a random road from the list of all roads
     * @return A randomly selected road, or null if the road list is empty
     */
    private Road createRandomRoad() {
        if (roads.isEmpty()) {
            return null;
        }
        int randomIndex = (int) (Math.random() * roads.size());
        return roads.get(randomIndex);
    }

    /**
     * Creates a random point on a random road
     * @return A new Point with random position on a random road, or null if no roads exist
     */
    public Point createRandomPoint() {
        Road randomRoad = createRandomRoad();
        if (randomRoad == null) {
            return null;
        }
        return createRandomPointOnRoad(randomRoad);
    }

    /*
     * Update intersection when have car
     */
    public void updateIntersectionRules() {
        for (Intersection intersection : intersections) {
            intersection.handlePriority();
        }
    }
}
