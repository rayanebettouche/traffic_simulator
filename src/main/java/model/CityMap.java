package model;

import model.Intersection;
import model.Road;
import model.Point;
import java.io.*;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import model.Vehicules.Vehicles;

/*Based on wenxiang's idea, I've reconstructed the map.
 *now has only three lists to store everything. 
 *List of intersections and roads
 *and a list of stop point for the car */

public class CityMap {
    private List<Intersection> intersections;// list of intersections
    private List<Road> roads;// list of roads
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

    public CityMap(int width, int max_width, int height, int max_height) {
        this();
        genearte_city(width, max_width, height, max_height);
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
    public void addVehicle(Vehicles vehicle) {
        vehicles.add(vehicle);
    }

    /*
     * add point
     */

    public void addStoppoint(Point point) {
        stopPoints.add(point);
    }

    /*
     * add building to the list
     */
    public void addBuilding(Buildings building) {
        buildings.add(building);
    }

    /*
     * find a intersection by id
     */

    public Intersection findIntersectionByid(int id) {
        for (Intersection intersection : intersections) {
            if (intersection.getId() == id) {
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
        for (Point point : stopPoints) {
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

    /*
     * public static CityMap makeExample() {
     * CityMap cityMap = new CityMap();
     * try {
     * BufferedReader br = new BufferedReader(new
     * FileReader("src/main/resources/citymap.txt"));
     * String line;
     * boolean readingIntersections = false;
     * boolean readingRoads = false;
     * boolean readingPoints = false;
     * 
     * // Get the infromation of the txt
     * while ((line = br.readLine()) != null) {
     * line = line.trim();
     * if (line.isEmpty() || line.startsWith("#")) {
     * if (line.startsWith("# Intersections")) {
     * readingIntersections = true;
     * readingRoads = false;
     * readingPoints = false;
     * } else if (line.startsWith("# Roads")) {
     * readingIntersections = false;
     * readingRoads = true;
     * readingPoints = false;
     * } else if (line.startsWith("# Points")) {
     * readingIntersections = false;
     * readingRoads = false;
     * readingPoints = true;
     * }
     * continue;
     * }
     * 
     * String[] parts = line.split("\\s+");
     * if (readingIntersections) {
     * // Intersection: ID Name X Y
     * int id = Integer.parseInt(parts[0]);
     * String name = parts[1];
     * double x = Double.parseDouble(parts[2]);
     * double y = Double.parseDouble(parts[3]);
     * cityMap.addIntersection(new Intersection(id, name, x, y));
     * 
     * } else if (readingRoads) {
     * // Road: ID Name Start_ID End_ID MaxSpeed Lanes Length TrafficLight
     * int id = Integer.parseInt(parts[0]);
     * String name = parts[1];
     * int startId = Integer.parseInt(parts[2]);//Startintersection
     * int endId = Integer.parseInt(parts[3]); // Endintersection
     * int maxSpeed = Integer.parseInt(parts[4]); //Speed
     * int numLanes = Integer.parseInt(parts[5]);// Lanes
     * double length = Double.parseDouble(parts[6]); // Length
     * boolean hasTrafficLight = Boolean.parseBoolean(parts[7]); // Lights
     * 
     * Intersection start = cityMap.findIntersectionByid(startId);
     * Intersection end = cityMap.findIntersectionByid(endId);
     * if (start != null && end != null) {
     * Road road = new Road(id, name, start, end, maxSpeed, numLanes,
     * hasTrafficLight);
     * cityMap.addRoad(road);
     * }
     * 
     * } else if (readingPoints) {
     * // Point: ID X Y Road_ID
     * int id = Integer.parseInt(parts[0]); // id
     * double x = Double.parseDouble(parts[1]);
     * double y = Double.parseDouble(parts[2]);
     * int roadId = Integer.parseInt(parts[3]); // Road
     * 
     * Road road = cityMap.findRoadById(roadId);
     * if (road != null) {
     * cityMap.addStoppoint(new Point(id, x, y, road));
     * }
     * }
     * }
     * br.close();
     * } catch (IOException e) {
     * e.printStackTrace();
     * }
     * return cityMap;
     * }
     */

    public ArrayList<Integer> generate_Y_positions(int height, int maxHeight) {

        ArrayList<Integer> Y_positions = new ArrayList<>();
        int acc = 0;
        while (true) {
            Random rand = new Random();
            int num = rand.nextInt(50, maxHeight);
            if (acc + num > height) {
                Y_positions.add(height - acc);
                break;
            } else {
                Y_positions.add(acc + num);
                acc += num;
            }

        }
        return Y_positions;
    }

    public ArrayList<Integer> generate_X_positions(int width, int maxwidth) {

        ArrayList<Integer> X_positions = new ArrayList<>();
        int acc = 0;
        while (true) {
            Random rand = new Random();
            int num = rand.nextInt(50, maxwidth);
            if (acc + num > width) {
                X_positions.add(width - acc);
                break;
            } else {
                X_positions.add(acc + num);
                acc += num;
            }

        }
        return X_positions;
    }

    ArrayList<int[]> generate_positions(int width, int maxwidth, int height, int maxHeight) {
        ArrayList<int[]> positions = new ArrayList<>();
        for (int X_position : generate_X_positions(height, maxHeight)) {
            for (int Y_position : generate_Y_positions(height, maxHeight)) {
                int[] position = new int[2];
                position[0] = X_position;
                position[1] = Y_position;
                positions.add(position);
            }
        }
        return positions;
    }

    void generate_Intersections(int width, int maxwidth, int height, int maxHeight) {
        int id = 0;
        this.intersections = new ArrayList<>();
        for (int[] coordonne : generate_positions(width, maxwidth, height, maxHeight)) {
            Intersection intersection = new Intersection(id, "INTERSECTION" + id, coordonne[1], coordonne[2]);
            intersections.add(intersection);
        }
    }

    public Intersection[] get_next_Intersections(Intersection start) {
        if (intersections == null)
            return null;
        Intersection[] nextIntersection = new Intersection[2];
        for (Intersection intersection : intersections) {
            if (intersection != start) {
                if (intersection.getX() == start.getX()) {
                    if (nextIntersection[0] == null) {
                        nextIntersection[0] = intersection;
                    } else {
                        if (nextIntersection[0].getY() < start.getY()) {
                            nextIntersection[0] = null;
                        } else {
                            if (nextIntersection[0].getY() - start.getY() > intersection.getY() - start.getY()) {
                                nextIntersection[0] = intersection;
                            }
                        }

                    }
                }
                if (intersection.getY() == start.getY()) {
                    if (nextIntersection[1] == null) {
                        nextIntersection[1] = intersection;
                    } else {
                        if (nextIntersection[1].getX() < start.getX()) {
                            nextIntersection[1] = null;
                        } else {
                            if (nextIntersection[1].getX() - start.getX() > intersection.getX() - start.getX()) {
                                nextIntersection[1] = intersection;
                            }
                        }

                    }
                }

            }
        }

        return nextIntersection;

    }

    public void generate_Roads() {
        int id = 0;
        if (intersections == null)
            return;
        if (roads == null) {
            roads = new ArrayList<>();
        }
        for (Intersection intersection : intersections) {
            id += 2;
            Intersection[] nexIntersections = get_next_Intersections(intersection);
            Road road1 = new Road(id - 1, "ROAD" + (id - 1), intersection, nexIntersections[0], 50, 2, null);
            TrafficLight trafficLight = new TrafficLight(id - 1, road1, 30, 30, 5);
            Road road2 = new Road(id, "ROAD" + id, intersection, nexIntersections[1], 50, 2, null);
            TrafficLight trafficLight2 = new TrafficLight(id, road2, 30, 30, 5);
            road1.setTrafficLight(trafficLight);
            road2.setTrafficLight(trafficLight2);
            intersection.addOutgoingRoad(road1);
            intersection.addOutgoingRoad(road2);
            nexIntersections[1].addIncomingRoad(road2);
            nexIntersections[0].addIncomingRoad(road1);
            roads.add(road1);
            roads.add(road2);

        }
    }

    public void genearte_city(int width, int max_width, int height, int max_height) {
        generate_Intersections(width, max_width, height, max_height);
        generate_Roads();
    }

}
