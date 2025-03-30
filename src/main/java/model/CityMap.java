package model;

import model.Intersection;
import model.Road;
import model.Point;
import java.io.*;
import java.lang.reflect.Array;
import java.rmi.server.RMIClassLoaderSpi;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.awt.*;

import model.Vehicules.Ambulance;
import model.Vehicules.Car;
import model.Vehicules.Motorcycle;
import model.Vehicules.SportCar;
import model.Vehicules.Truck;
import model.Vehicules.Vehicles;
import utils.Direction;

/*Based on wenxiang's idea, I've reconstructed the map.
 *now has only three lists to store everything. 
 *List of intersections and roads
 *and a list of stop point for the car */

public class CityMap implements Serializable {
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

    public CityMap(int width, int height) {
        this();
        genearte_city(width, height);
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

    public ArrayList<Rectangle> generate_Y_positions(int width, int height) {
        ArrayList<Rectangle> Y_positions = new ArrayList<>();
        int acc = 0;
        Random random = new Random();
        // Générer les positions Y avec un espacement uniforme
        while (true) {
            int rand = random.nextInt(100, 350);
            int nblanes = random.nextInt(1, 4);
            int Road_height = nblanes * Lane.LANE_WIDTH;
            if (acc + rand < height) {
                Y_positions.add(new Rectangle(0, acc, width, Road_height));
                acc += rand + Road_height;
            } else {
                Y_positions.add(new Rectangle(0, height - nblanes * Lane.LANE_WIDTH, width, Road_height));
                break;
            }

        }
        return Y_positions;
    }

    public ArrayList<Rectangle> generate_X_positions(int width, int height) {
        ArrayList<Rectangle> X_positions = new ArrayList<>();
        int acc = 0;
        Random random = new Random();
        // Générer les positions Y avec un espacement uniforme
        while (true) {
            int rand = random.nextInt(100, 300);
            int nblanes = random.nextInt(1, 3);
            int Road_width = nblanes * Lane.LANE_WIDTH;
            if (acc + rand < width) {
                X_positions.add(new Rectangle(acc, 0, Road_width, height));
                acc += rand + Road_width;
            } else {
                X_positions.add(new Rectangle(0, height - nblanes * Lane.LANE_WIDTH, width, Road_width));
                break;
            }

        }
        return X_positions;
    }

    void generate_Intersections_and_Roads(int width, int height) {
        int id = 0;
        this.intersections = new ArrayList<>();
        this.roads = new ArrayList<>();
        ArrayList<Rectangle> horizontal_roads = generate_Y_positions(width, height);
        ArrayList<Rectangle> vertical_roads = generate_X_positions(width, height);
        Intersection lastIntersection = null;
        for (Rectangle rect : horizontal_roads) {
            int numlanes = (int) rect.getHeight() / Lane.LANE_WIDTH;
            lastIntersection = null;
            for (Rectangle rect2 : vertical_roads) {
                if (rect.intersects(rect2)) {
                    Rectangle intersection = rect.intersection(rect2);
                    Intersection intersection2 = new Intersection(id, "intersction" + id, intersection.x,
                            intersection.y);
                    intersections.add(intersection2);
                    if (lastIntersection != null) {
                        Road road = new Road(id, "Road" + id, lastIntersection, intersection2, 50, numlanes,
                                new TrafficLight());
                        roads.add(road);

                        lastIntersection.addOutgoingRoad(road);
                        intersection2.addIncomingRoad(road);
                    }
                    lastIntersection = intersection2;
                    id++;
                }
            }
        }
        for (Rectangle rect : vertical_roads) {
            int numlanes = (int) rect.getWidth() / Lane.LANE_WIDTH;
            lastIntersection = null;
            for (Rectangle rect2 : horizontal_roads) {
                if (rect.intersects(rect2)) {
                    Rectangle intersection = rect.intersection(rect2);
                    Intersection intersection2 = getIntersection((int) intersection.getX(), (int) intersection.getY());
                    if (lastIntersection != null) {
                        Road road = new Road(id, "Road" + id, lastIntersection, intersection2, 50, numlanes,
                                new TrafficLight());
                        roads.add(road);
                        lastIntersection.addOutgoingRoad(road);
                        intersection2.addIncomingRoad(road);
                    }
                    lastIntersection = intersection2;
                    id++;
                }
            }
        }

        for (Road road : roads) {
            // get all the direction of the road
            //Set<Direction> laneDirections = new HashSet<>();
            //for (Lane lane : road.getLanes()) {
                //laneDirections.add(lane.getDirection());
            //}
    
            //Direction mainDir = road.getDirection();
            //Direction oppDir = getOpposite(mainDir);
    
            TrafficLight tlEnd = null;
            TrafficLight tlStart = null;
    
            // if the road has the same direction lane then have endtrafficlight
            //if (laneDirections.contains(mainDir)) {
                tlEnd = road.buildTrafficLights(road.getEndIntersection());
            //}
            // if the road has the opposite direction lane then have starttrafficlight
            //if (laneDirections.contains(oppDir)) {
                tlStart = road.buildTrafficLights(road.getStartIntersection());
            //}
    
            // or it will be null
            road.setTrafficLights(tlEnd, tlStart);
        }

    }

    Intersection getIntersection(int x, int y) {
        if (intersections == null)
            return null;
        for (Intersection intersection : intersections) {
            if (intersection.getX() == x && intersection.getY() == y) {
                return intersection;
            }
        }
        return null;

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

    void generate_Vehicles(int nb_roads) {
        Random random = new Random();
        Vehicles vehicles = null;
        for (Road road : roads) {
            for (int i = 0; i < 3; i++) {
                int rand = random.nextInt(5);

                switch (rand) {
                    case 0:
                        vehicles = new Car(road);
                        break;
                    case 1:
                        vehicles = new Ambulance(road);
                        break;
                    case 2:
                        vehicles = new SportCar(road);
                        break;
                    case 3:
                        vehicles = new Motorcycle(road);
                        break;
                    case 4:
                        vehicles = new Truck(road);
                        break;
                    default:
                        break;
                }
                this.vehicles.add(vehicles);
            }
        }

    }

    public List<Vehicles> getVehicles() {
        return vehicles;
    }

    public void genearte_city(int width, int height) {
        generate_Intersections_and_Roads(width, height);
        generate_buildings();
        trafficlightManagers = new ArrayList<>();
        for (Intersection intersection : intersections) {
            TrafficlightManager manager = new TrafficlightManager(intersection);
            manager.coordinateInitialState();
            trafficlightManagers.add(manager);
        }
        System.out.println("le nombre de routes genere est ;" + roads.size());
        System.out.println("le nombre d inetrsectoins est :" + intersections.size());
        System.out.println("le nombre de buildings generes " + buildings.size());
    }

    private Direction getOpposite(Direction d) {
        switch (d) {
            case NORTH: return Direction.SOUTH;
            case SOUTH: return Direction.NORTH;
            case EAST:  return Direction.WEST;
            case WEST:  return Direction.EAST;
            default:    return d;
        }
    }


}
