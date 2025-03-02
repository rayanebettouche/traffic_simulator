package model;

import model.Intersection;
import model.Road;
import model.Point;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

import model.Vehicules.Vehicles;

/*Based on wenxiang's idea, I've reconstructed the map.
 *now has only three lists to store everything. 
 *List of intersections and roads
 *and a list of stop point for the car */

public class CityMap {
    private List<Intersection> intersections;//list of intersections
    private List<Road> roads;//list of roads
    private List<Point> stopPoints;// list of stop points; 
    private List<Vehicles> vehicles;
    private List<Buildings> buildings; // list of buildings

    /*
     * Constructs of the CityMap
     */

    public CityMap() {
        this.intersections = new ArrayList<>();
        this.roads = new ArrayList<>();
        this.stopPoints = new ArrayList<>();
        this.vehicles = new ArrayList<>();
        this.buildings = new ArrayList<>();
    }

    /*
     * add intersection to the list
     */

    public void addIntersection(Intersection intersection) {
        intersections.add(intersection);
    }

    /*
     * add road to the list
     */

    public void addRoad(Road road) {
        roads.add(road);
    }

     /*
     * add vehicle to the list
     */
    public void addVehicle(Vehicles vehicle){
        vehicles.add(vehicle);
    }

    /*
     * add point
     */

    public void addStoppoint(Point point){
        stopPoints.add(point);
    }

    /*
     * add building to the list
     */
    public void addBuilding(Buildings building){
        buildings.add(building);
    }

    /*
     * find a intersection by id
     */

    public Intersection findIntersectionByid(int id){
        for(Intersection intersection : intersections){
            if(intersection.getId() == id){
                return intersection;
            }
        }
        return null;
    }

    /*
     * find road by id
     */

    public Road findRoadById(int id) {
        for (Road road : roads) {
            if (road.getId() == id) {
                return road;
            }
        }
        return null;
    }

    public Point findPointById(int id) {
        for (Point point : stopPoints){
            if (point.getId() == id) {
                return point;
            }
        }
        return null;
    }
    /*
     * two getter for two list
     */

    public List<Intersection> getIntersections() {
        return intersections;
    }

    public List<Road> getRoads() {
        return roads;
    }

    public List<Buildings> getBuildings() {
        return buildings;
    }

    public List<Vehicles> getVehicles() {
        return vehicles;
    }

	


    public static CityMap makeExample() {
    CityMap cityMap = new CityMap();
    try {
        BufferedReader br = new BufferedReader(new FileReader("src/main/resources/citymap.txt"));
        String line;
        boolean readingIntersections = false;
        boolean readingRoads = false;
        boolean readingPoints = false;
        
        // Get the infromation of the txt
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                if (line.startsWith("# Intersections")) {
                    readingIntersections = true;
                    readingRoads = false;
                    readingPoints = false;
                } else if (line.startsWith("# Roads")) {
                    readingIntersections = false;
                    readingRoads = true;
                    readingPoints = false;
                } else if (line.startsWith("# Points")) {
                    readingIntersections = false;
                    readingRoads = false;
                    readingPoints = true;
                }
                continue;
            }

            String[] parts = line.split("\\s+");
            if (readingIntersections) {
                // Intersection: ID Name X Y
                int id = Integer.parseInt(parts[0]);
                String name = parts[1];
                double x = Double.parseDouble(parts[2]);
                double y = Double.parseDouble(parts[3]);
                //cityMap.addIntersection(new Intersection(id, name, x, y));

            } else if (readingRoads) {
                // Road: ID Name Start_ID End_ID MaxSpeed Lanes Length TrafficLight
                int id = Integer.parseInt(parts[0]);
                String name = parts[1];
                int startId = Integer.parseInt(parts[2]);//Startintersection
                int endId = Integer.parseInt(parts[3]); // Endintersection
                int maxSpeed = Integer.parseInt(parts[4]); //Speed
                int numLanes = Integer.parseInt(parts[5]);// Lanes
                double length = Double.parseDouble(parts[6]); // Length
                boolean hasTrafficLight = Boolean.parseBoolean(parts[7]); // Lights

                Intersection start = cityMap.findIntersectionByid(startId);
                Intersection end = cityMap.findIntersectionByid(endId);
                if (start != null && end != null) {
                    //Road road = new Road(id, name, start, end, maxSpeed, numLanes, hasTrafficLight);
                    //cityMap.addRoad(road);
                }

            } else if (readingPoints) {
                //  Point: ID X Y Road_ID
                int id = Integer.parseInt(parts[0]); // id
                double x = Double.parseDouble(parts[1]);
                double y = Double.parseDouble(parts[2]);
                int roadId = Integer.parseInt(parts[3]); // Road

                Road road = cityMap.findRoadById(roadId);
                if (road != null) {
                    cityMap.addStoppoint(new Point(id, x, y, road));
                }
            }
        }
        br.close();
    } catch (IOException e) {
        e.printStackTrace();
    }
    return cityMap;
}

    
}