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
    private List<TrafficlightManager> trafficlightManagers;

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

    public List<Vehicles> getVehicles() {
        return vehicles;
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

    public ArrayList<Integer> generate_Y_positions(int height, int maxHeight, int spacing) {
        ArrayList<Integer> Y_positions = new ArrayList<>();
        int acc = 0;
        // Générer les positions Y avec un espacement uniforme
        while (true) {
            if (acc + spacing < height) {
                Y_positions.add(acc);
                acc += 150 + spacing;
            } else {
                Y_positions.add(height - 60);
                break;
            }

        }
        return Y_positions;
    }

    public ArrayList<Integer> generate_X_positions(int width, int maxWidth, int spacing) {
        ArrayList<Integer> X_positions = new ArrayList<>();
        int acc = 0;
        // Générer les positions X avec un espacement uniforme
        while (true) {
            if (acc + spacing < width) {
                X_positions.add(acc);
                acc += 150 + spacing;
            } else {
                X_positions.add(width - 60);
                break;
            }
        }
        return X_positions;
    }

    ArrayList<int[]> generate_positions(int width, int maxwidth, int height, int maxHeight) {
        ArrayList<int[]> positions = new ArrayList<>();
        for (int X_position : generate_X_positions(width, maxwidth, 60)) {
            for (int Y_position : generate_Y_positions(height, maxHeight, 60)) {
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
            Intersection intersection = new Intersection(id, "INTERSECTION" + id, coordonne[0], coordonne[1]);
            TrafficlightManager manager = new TrafficligthManager(intersection);
            manager.coordinateInitialState();
            trafficlightManagers.add(manager);
            intersections.add(intersection);
            id++;
        }

    }

    public Intersection[] get_next_Intersections(Intersection start) {
        Intersection closest_vertical_intersection = null;
        Intersection closest_horizontal_Intersection = null;
        if (intersections == null)
            return null;
        Intersection[] nextIntersection = new Intersection[2];
        for (Intersection intersection : intersections) {
            if (intersection != start) {
                if (intersection.getX() == start.getX()) {// vertical roads
                    if (intersection.getY() > start.getY()) {
                        if (closest_vertical_intersection == null)
                            closest_vertical_intersection = intersection;
                        if (closest_vertical_intersection.getY() - start.getY() > intersection.getY() - start.getY()) {
                            closest_vertical_intersection = intersection;
                        }
                    }
                }
                if (intersection.getY() == start.getY()) {// horizontal roads
                    if (intersection.getX() > start.getX()) {
                        if (closest_horizontal_Intersection == null)
                            closest_horizontal_Intersection = intersection;
                        if (closest_horizontal_Intersection.getX() - start.getX() > intersection.getX()
                                - start.getX()) {
                            closest_horizontal_Intersection = intersection;
                        }
                    }

                }
            }

        }
        nextIntersection[0] = closest_horizontal_Intersection;
        nextIntersection[1] = closest_vertical_intersection;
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

            if (nexIntersections[0] != null) {
                Road road1 = new Road(id - 1, "ROAD" + (id - 1), intersection, nexIntersections[0], 50, 2, null);
                TrafficLight trafficLight = new TrafficLight(id - 1, road1, 30, 30, 5);
                road1.setTrafficLight(null);
                roads.add(road1);
                ;

            }
            if (nexIntersections[1] != null) {
                Road road2 = new Road(id, "ROAD" + id, intersection, nexIntersections[1], 50, 2, null);
                road2.setTrafficLight(null);
                roads.add(road2);
            }

        }
    }

    public void generate_buildings() {
        Intersection[] next_intersections = new Intersection[2];
        if (intersections == null) {
            return;
        }
        if (this.buildings == null)
            buildings = new ArrayList<>();
        for (Intersection intersection : this.intersections) {
            next_intersections = get_next_Intersections(intersection);
            int x = intersection.getX() + intersection.getWidth();
            int y = intersection.getY() + intersection.getHeight();
            if (next_intersections[0] != null && next_intersections[1] != null) {
                int width = (int) intersection.distanceTo(next_intersections[0]);
                int height = (int) intersection.distanceTo(next_intersections[1]);
                Random random = new Random();
                int rand = random.nextInt(1000);
                Buildings building = null;
                switch (rand % 5) {
                    case 0:
                        building = new Hospital(width, height, x, y);
                        break;
                    case 1:
                        building = new IndustrialBuilding(width, height, x, y);
                        break;
                    case 2:
                        building = new Mall(width, height, x, y);
                        break;
                    case 3:
                        building = new School(width, height, x, y);
                        break;
                    case 4:
                        building = new Hospital(width, height, x, y);
                        break;

                }
                buildings.add(building);
            }

        }
    }

    public void genearte_city(int width, int max_width, int height, int max_height) {
        generate_Intersections(width, max_width, height, max_height);
        generate_Roads();
        generate_buildings();
        System.out.println("le nombre de buildings generes " + buildings.size());
    }

}
