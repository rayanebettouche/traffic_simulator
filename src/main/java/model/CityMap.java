package model;

import java.awt.BasicStroke;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.io.Serializable;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.PathIterator;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import javax.swing.SwingUtilities;
import javax.swing.Timer;
import model.Vehicules.Vehicles;
import utils.Direction;
import model.Vehicules.Ambulance;
import model.Vehicules.Car;
import model.Vehicules.Motorcycle;
import model.Vehicules.SportCar;
import model.Vehicules.Truck;
import model.Vehicules.Vehicles;
import utils.Utils;

/**
 * Represents a city map containing roads, intersections, vehicles, and buildings.
 * Provides functionality for generating and managing the layout of the city,
 * including roads, intersections, traffic lights, vehicles, and residences.
 * Supports serialization and deserialization to save and restore city state
 */
public class CityMap implements Serializable {
    /**
     * Width of the city map in pixels
     */
    private int width;

    /**
     * Height of the city map in pixels
     */
    private int height;

    /**
     * List of all intersections within the city
     */
    private List<Intersection> intersections;

    /**
     * List of all roads within the city
     */
    private List<Road> roads;

    /**
     * List of designated stop points on the map
     */
    private List<Point> stopPoints;

    /**
     * List of vehicles currently in the city.
     */
    private List<Vehicles> vehicles;

    /**
     * List of residences/buildings in the city.
     */
    private List<Residences> residences;

    /**
     * Managers responsible for controlling traffic lights at intersections
     */
    private List<TrafficlightManager> trafficlightManagers;

    /**
     * Areas occupied by roads, used for collision and layout calculations
     * Transient because it is recalculated and not serialized directly
     */
    private transient List<Area> roadSides;

    /**
     * Area occupied by all elements (roads, buildings) on the map
     * Transient and rebuilt on load
     */
    private transient Area occupiedArea;

    /**
     * Serializable polygons representing occupied areas, for saving/loading
     */
    private List<Polygon> occupiedPolygons;

    /**
     * Serializable polygons representing road sides, for saving/loading
     */
    private List<Polygon> roadSidePolygons;

    /**
     * Timer controlling the city simulation, updating vehicle movement
     * Marked transient since it is not serialized
     */
    private transient Timer timer;

    /*
     * Constructor of the CityMap
     */

    public CityMap() {
        this.intersections = new ArrayList<>();
        this.roads = new ArrayList<>();
        this.stopPoints = new ArrayList<>();
        this.vehicles = new ArrayList<>();
        this.residences = new ArrayList<>();
        this.occupiedArea = new Area();
        this.roadSides = new ArrayList<>();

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

    public int getHeight() {
        return height;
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
    public void addBuilding(Residences residence) {
        residences.add(residence);
    }

    /**
     * Finds an intersection by its id
     * 
     * @param id the id of the intersection to find
     * @return the intersection with the given id, or null if not found
     */
    public Intersection findIntersectionByid(int id) {
        for (Intersection intersection : intersections) {
            if (intersection.getId() == id) {
                return intersection;
            }
        }
        return null;
    }

    /**
     * Finds a road by its id
     * 
     * @param id the id of the road to find
     * @return the road with the given id, or null if not found
     */
    public Road findRoadById(int id) {
        for (Road road : roads) {
            if (road.getId() == id) {
                return road;
            }
        }
        return null;
    }

    /**
     * Finds a stop point by its id
     * 
     * @param id the id of the stop point to find
     * @return the stop point with the given id, or null if not found
     */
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

    public int getWidth() {
        return width;
    }

    public List<Road> getRoads() {
        return roads;
    }

    public List<Residences> getResidences() {
        return residences;
    }

    public List<Area> getRoadSides() {
        return roadSides;
    }

    /**
     * Generates a list of horizontal road rectangles positioned randomly within the specified dimensions
     * 
     * @param width  the total width available
     * @param height the total height available
     * @return list of rectangles representing horizontal roads
     */
    public ArrayList<Rectangle> generate_Y_positions(int width, int height) {
        ArrayList<Rectangle> Y_positions = new ArrayList<>();
        int acc = 0;
        Random random = new Random();
        while (true) {
            int rand = random.nextInt(150, 450);
            int nblanes = random.nextInt(1, 4);
            int Road_height = nblanes * Lane.LANE_WIDTH;
            if (acc + rand + Road_height < height) {
                Rectangle rect = new Rectangle(0, acc, width, Road_height);
                Y_positions.add(rect);
                occupiedArea.add(new Area(rect));
                acc += rand + Road_height;
            } else {
                if (acc + Road_height < height) {
                    Rectangle rect = new Rectangle(0, acc, width, Road_height);
                    Y_positions.add(rect);
                    occupiedArea.add(new Area(rect));
                }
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
            int rand = random.nextInt(150, 400);
            int nblanes = random.nextInt(1, 3);
            int Road_width = nblanes * Lane.LANE_WIDTH;
            if (acc + rand < width) {
                Rectangle rect = new Rectangle(acc, 0, Road_width, height);
                X_positions.add(rect);
                occupiedArea.add(new Area(rect));
                acc += rand + Road_width;
            } else {
                Rectangle rect = new Rectangle(0, height - nblanes * Lane.LANE_WIDTH, width, Road_width);
                X_positions.add(rect);
                occupiedArea.add(new Area(rect));
                break;
            }
        }
        return X_positions;
    }

    void generate_testMap() {

        Intersection i1 = new Intersection(1, "intersection1", 0, 0, 150, 150);
        Intersection i2 = new Intersection(2, "intersection2", 600, 0, 150, 150);
        Intersection i3 = new Intersection(3, "intersection3", 600, 600, 150, 150);
        Intersection i4 = new Intersection(4, "intersection4", 0, 600, 150, 150);
        Road r1 = new Road(1, "road1", i1, i2, 50, 2, 1, null);
        Road r2 = new Road(2, "road2", i2, i3, 60, 2, 1, null);
        Road r3 = new Road(3, "road3", i3, i4, 30, 2, 1, null);
        Road r4 = new Road(4, "road4", i4, i1, 50, 2, 1, null);

        intersections.addAll(List.of(i1, i2, i3, i4));
        roads.addAll(List.of(r1, r2, r3, r4));

        Vehicles car = new Car(0, 0, r1.getLanes().get(0), r1);
        Vehicles truck = new Truck(600, 0, r2.getLanes().get(0), r2);
        Vehicles sport = new SportCar(600, 600, r3.getLanes().get(0), r3);
        vehicles.add(sport);
        vehicles.add(truck);
        vehicles.add(car);
        r1.getLanes().get(0).getVehicles().add(car);
        r2.getLanes().get(0).getVehicles().add(truck);
        r3.getLanes().get(0).getVehicles().add(sport);

        Vehicles car2 = new Car(150, 0, r1.getLanes().get(1), r1);
        Vehicles truck2 = new Truck(600, 150, r2.getLanes().get(1), r2);
        Vehicles sport2 = new SportCar(500, 600, r3.getLanes().get(1), r3);
        vehicles.add(sport2);
        vehicles.add(truck2);
        vehicles.add(car2);
        r1.getLanes().get(1).getVehicles().add(car2);
        r2.getLanes().get(1).getVehicles().add(truck2);
        r3.getLanes().get(1).getVehicles().add(sport2);
    }

    void generate_Intersections_and_Roads(int width, int height) {
        Random random = new Random();
        int id = 0;
        this.intersections = new ArrayList<>();
        this.roads = new ArrayList<>();
        ArrayList<Rectangle> horizontal_roads = generate_Y_positions(width, height);
        ArrayList<Rectangle> vertical_roads = generate_X_positions(width, height);
        Intersection lastIntersection = null;
        for (Rectangle rect : horizontal_roads) {
            int numlanes = (int) rect.getHeight() / Lane.LANE_WIDTH;
            int numdirectLanes = random.nextInt(numlanes);
            lastIntersection = null;
            for (Rectangle rect2 : vertical_roads) {
                if (rect.intersects(rect2)) {
                    Rectangle intersection = rect.intersection(rect2);
                    Intersection intersection2 = new Intersection(id, "intersction" + id, intersection.x,
                            intersection.y, (int) intersection.getWidth(), (int) intersection.getHeight());
                    intersections.add(intersection2);
                    if (lastIntersection != null) {
                        Road road = new Road(id, "Road" + id, lastIntersection, intersection2, 50, numlanes,
                                numdirectLanes, new TrafficLight());
                        roads.add(road);
                        road.getStartIntersection().getRoads().add(road);
                        road.getEndIntersection().getRoads().add(road);
                    }
                    lastIntersection = intersection2;
                    id++;
                }
            }

        }
        for (Rectangle rect : vertical_roads) {
            int numlanes = (int) rect.getWidth() / Lane.LANE_WIDTH;
            lastIntersection = null;
            int numdirectLanes = random.nextInt(numlanes);
            for (Rectangle rect2 : horizontal_roads) {
                if (rect.intersects(rect2)) {
                    Rectangle intersection = rect.intersection(rect2);
                    Intersection intersection2 = getIntersection((int) intersection.getX(), (int) intersection.getY());
                    if (lastIntersection != null) {
                        Road road = new Road(id, "Road" + id, lastIntersection, intersection2, 50, numlanes,
                                numdirectLanes,
                                new TrafficLight());
                        roads.add(road);
                        road.getStartIntersection().getRoads().add(road);
                        road.getEndIntersection().getRoads().add(road);
                    }
                    lastIntersection = intersection2;
                    id++;
                }

            }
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

    public void generate_Vehicles() {
        for (Road road : roads) {
            for (Lane lane : road.getLanes()) {
                vehicles.addAll(lane.getVehicles());
            }
        }
    }

    public Area get_FreeArea(int width, int height) {
        Area area = new Area(new Rectangle(width, height));
        area.subtract(occupiedArea);
        return area;
    }

    public List<Vehicles> getVehicles() {
        return vehicles;
    }

    public void randomise_city() {
        if (roads == null)
            return;
        Random random = new Random();
        for (int i = 0; i < roads.size(); i++) {
            int rand = random.nextInt(100);
            if (rand >= 70) {
                Road road = roads.get(i);
                roads.remove(i);
                if (road.isHorizontal()) {
                    residences.add(new Garden(road.getX(), road.getY(), road.getLength(), road.getWidth()));
                } else if (road.isVertical()) {
                    residences.add(new Garden(road.getX(), road.getY(), road.getWidth(), road.getLength()));
                }
                road.getStartIntersection().Remove(road);
                road.getEndIntersection().Remove(road);

            }
        }

        /*
         * for (Intersection intersection : intersections) {
         * intersection.getIncomingRoads().removeIf(r -> !roads.contains(r));
         * intersection.getOutgoingRoads().removeIf(r -> !roads.contains(r));
         * }
         */

        /*
         * for (Road road : roads) {
         * // get all the direction of the road
         * Set<Direction> laneDirections = new HashSet<>();
         * for (Lane lane : road.getLanes()) {
         * laneDirections.add(lane.getDirection());
         * }
         * 
         * TrafficLight tl = null;
         * 
         * tle = road.buildTrafficLights(road.getEndIntersection());
         * tls
         * road.setTrafficLights(tl);
         * }
         */
    }

    Intersection get_Random_Intersection() {
        if (intersections == null)
            return null;
        Random random = new Random();
        return intersections.get(random.nextInt(intersections.size()));
    }

    ArrayList<Intersection> generate_Intersection_pool(int size) {
        ArrayList<Intersection> result = new ArrayList<>();

        for (int i = 0; i < size; i++) {
            result.add(get_Random_Intersection());
        }
        return result;

    }

    public void attribute_Paths() {
        if (vehicles == null)
            return;
        for (Vehicles vehicle : vehicles) {
            vehicle.setIntersectionPool(intersections);
        }
    }

    public void launch_city() {
        if (timer == null)
            timer = new Timer(100, e -> {
                for (Vehicles vehicle: vehicles){
                    vehicle.roll();
                    SwingUtilities.invokeLater(() -> {
                        if (vehicle.isBlocked()) {
                            remplaceVehicles(vehicle);
                            vehicles.remove(vehicle);
                            System.out.println("removed");
                        }
                    });

                }
            });
        timer.start();
    }

    public void remplaceVehicles(Vehicles vehicle) {
        Random random = new Random();
        vehicle.getCurrentLane().getVehicles().remove(vehicle);
        Road r = roads.get(random.nextInt(roads.size()));
        Lane l = r.getLanes().get(random.nextInt(r.getLanes().size()));

        Vehicles v = new Car(0, 0, l, r);
        int type = random.nextInt(5);
        if (type == 0)
            v = new Car(0, 0, l, r);
        if (type == 1)
            v = new Ambulance(0, 0, l, r);
        if (type == 2)
            v = new Truck(0, 0, l, r);
        if (type == 3)
            v = new Motorcycle(0, 0, l, r);
        if (type == 4)
            v = new SportCar(0, 0, l, r);

        double x = r.isVertical() ? l.getX() + (-v.getWidth() + Lane.LANE_WIDTH) / 2 : l.getStartIntersection().getX() + random.nextInt(100);
        double y = r.isVertical() ? l.getStartIntersection().getY() + random.nextInt(100) : l.getY() + (-v.getWidth() + Lane.LANE_WIDTH) / 2;
        v.setX(x);
        v.setY(y);
        l.getVehicles().add(v);
        vehicles.add(v);
    }

    void generate_Road_Sides(Area area) {
        ArrayList<Polygon> polygons = Utils.decoup_Area(area);
        for (Polygon polygon : polygons) {
            BasicStroke stroke = new BasicStroke(30);
            Shape strokeshape = stroke.createStrokedShape(polygon);
            Area roadSideArea = new Area(strokeshape);
            roadSides.add(roadSideArea);
            occupiedArea.add(area);
        }
    }

    void genreate_buildings(Area area) {
        ArrayList<Polygon> polygons = Utils.decoup_Area(area);
        for (Polygon polygon : polygons) {
            Rectangle rect = polygon.getBounds();
            Residences residences = new Residences((int) rect.getX(), (int) rect.getY(), (int) rect.getWidth(),
                    (int) rect.getHeight());
            this.residences.add(residences);
            occupiedArea.add(new Area(rect));
        }
    }

    public void genearte_city(int width, int height) {
        this.width = width;
        this.height = height;
        generate_Intersections_and_Roads(width, height);
        genreate_buildings(get_FreeArea(width, height));
        randomise_city();
        for (Road road : roads) {
            road.setendTrafficLights(road.buildTrafficLights(road.getEndIntersection()));
            road.setStartTrafficLight(road.buildTrafficLights(road.getStartIntersection()));
        }
        // clean_city();
        // generate_testMap();
        generate_Vehicles();
        attribute_Paths();
        // generate_Road_Sides(get_FreeArea(width, height));
        launch_city();

        trafficlightManagers = new ArrayList<>();
        for (Intersection inter : intersections) {
            TrafficlightManager manager = new TrafficlightManager(inter);
            manager.coordinateInitialState();
            trafficlightManagers.add(manager);
        }
        System.out.println("le nommbre de vehicules est :" + vehicles.size());
    }

    /**
     * Prepares the city map for serialization by converting the occupied and roadside areas
     * into polygon representations, which can be serialized
     */
    public void prepareForSave() {
        occupiedPolygons = new ArrayList<>();
        roadSidePolygons = new ArrayList<>();

        if (occupiedArea != null) {
            appendPolygonsFromArea(occupiedArea, occupiedPolygons);
        }

        if (roadSides != null) {
            for (Area area : roadSides) {
                appendPolygonsFromArea(area, roadSidePolygons);
            }
        }
    }

    private void appendPolygonsFromArea(Area area, List<Polygon> targetList) {
        PathIterator iterator = area.getPathIterator(null);
        double[] coords = new double[6];
        Polygon poly = new Polygon();
        while (!iterator.isDone()) {
            int type = iterator.currentSegment(coords);
            switch (type) {
                case PathIterator.SEG_MOVETO:
                case PathIterator.SEG_LINETO:
                    poly.addPoint((int) coords[0], (int) coords[1]);
                    break;
                case PathIterator.SEG_CLOSE:
                    targetList.add(poly);
                    poly = new Polygon();
                    break;
            }
            iterator.next();
        }
    }

    public void rebuildAfterLoad() {
        occupiedArea = new Area();
        if (occupiedPolygons != null) {
            for (Polygon p : occupiedPolygons) {
                occupiedArea.add(new Area(p));
            }
        }

        roadSides = new ArrayList<>();
        if (roadSidePolygons != null) {
            for (Polygon p : roadSidePolygons) {
                roadSides.add(new Area(p));
            }
        }
        for (Intersection inter : intersections) {
            TrafficlightManager manager = new TrafficlightManager(inter);
            manager.coordinateInitialState();
            trafficlightManagers.add(manager);
        }
    }

    public Timer getTimer() {
        return timer;
    }


}
