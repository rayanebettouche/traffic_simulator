package model;

import model.Vehicules.Vehicles;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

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
    


}
