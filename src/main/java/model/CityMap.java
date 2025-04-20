package model;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import javax.swing.Timer;

import model.Vehicules.Car;
import model.Vehicules.SportCar;
import model.Vehicules.Truck;
import model.Vehicules.Vehicles;

public class CityMap {
    private List<Intersection> intersections;// list of intersections
    private List<Road> roads;// list of roads
    private List<Point> stopPoints;// list of stop points;
    private List<Vehicles> vehicles;

    private List<Residences> residences; // list of buildings

    private List<TrafficlightManager> trafficlightManagers;

    private Timer timer;

    /*
     * Constructs of the CityMap
     */

    public CityMap() {
        this.intersections = new ArrayList<>();
        this.roads = new ArrayList<>();
        this.stopPoints = new ArrayList<>();
        this.vehicles = new ArrayList<>();
        this.residences = new ArrayList<>();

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
    public void addBuilding(Residences residence) {
        residences.add(residence);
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

    public List<Residences> getBuildings() {
        return residences;
    }

    public List<Residences> getResidences() {
        return residences;
    }

    public ArrayList<Rectangle> generate_Y_positions(int width, int height) {
        ArrayList<Rectangle> Y_positions = new ArrayList<>();
        int acc = 0;
        Random random = new Random();
        while (true) {
            int rand = random.nextInt(150, 450);
            int nblanes = random.nextInt(1, 4);
            int Road_height = nblanes * Lane.LANE_WIDTH;
            if (acc + rand + Road_height < height) {
                Y_positions.add(new Rectangle(0, acc, width, Road_height));
                acc += rand + Road_height;
            } else {
                if (acc + Road_height < height)
                    Y_positions.add(new Rectangle(0, acc, width, Road_height));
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
                X_positions.add(new Rectangle(acc, 0, Road_width, height));
                acc += rand + Road_width;
            } else {
                X_positions.add(new Rectangle(0, height - nblanes * Lane.LANE_WIDTH, width, Road_width));
                break;
            }

        }
        return X_positions;
    }

    void generate_testMap() {

        Intersection i1 = new Intersection(1, "intersection1", 0, 0);
        Intersection i2 = new Intersection(2, "intersection2", 600, 0);
        Intersection i3 = new Intersection(3, "intersection3", 600, 600);
        Intersection i4 = new Intersection(4, "intersection4", 0, 600);
        Road r1 = new Road(1, "road1", i1, i2, 50, 2, null);
        Road r2 = new Road(2, "road2", i2, i3, 60, 2, null);
        Road r3 = new Road(3, "road3", i3, i4, 30, 2, null);
        Road r4 = new Road(4, "road4", i4, i1, 50, 2, null);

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
    }

	void generate_vehicleTest(){
		

	}

    void generate_Intersections_and_Roads(int width, int height) {
        int id = 0;
        int level_hor = 0;
        int level_ver = 0;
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
                        if (level_hor % 2 == 0) {
                            Road road = new Road(id, "Road" + id, lastIntersection, intersection2, 50, numlanes,
                                    new TrafficLight());
                            roads.add(road);

                        } else {
                            Road road = new Road(id, "Road" + id, intersection2, lastIntersection, 50, numlanes,
                                    new TrafficLight());
                            roads.add(road);
                        }
                    }
                    lastIntersection = intersection2;
                    id++;
                }
            }
            level_hor++;
        }
        for (Rectangle rect : vertical_roads) {
            int numlanes = (int) rect.getWidth() / Lane.LANE_WIDTH;
            lastIntersection = null;
            for (Rectangle rect2 : horizontal_roads) {
                if (rect.intersects(rect2)) {
                    Rectangle intersection = rect.intersection(rect2);
                    Intersection intersection2 = getIntersection((int) intersection.getX(), (int) intersection.getY());
                    if (lastIntersection != null) {
                        if (level_ver % 2 == 1) {
                            Road road = new Road(id, "Road" + id, lastIntersection, intersection2, 50, numlanes,
                                    new TrafficLight());
                            roads.add(road);

                        } else {
                            Road road = new Road(id, "Road" + id, intersection2, lastIntersection, 50, numlanes,
                                    new TrafficLight());
                            roads.add(road);
                        }
                    }
                    lastIntersection = intersection2;
                    id++;
                }
            }
            level_ver++;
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
                    if (intersection.getY() > start.getY() && search_Horizontal_Road(intersection) != null) {
                        if (closest_vertical_intersection == null)
                            closest_vertical_intersection = intersection;
                        if (closest_vertical_intersection.getY() - start.getY() > intersection.getY() - start.getY()) {
                            closest_vertical_intersection = intersection;
                        }
                    }
                }
                if (intersection.getY() == start.getY()) {// horizontal roads
                    if (intersection.getX() > start.getX() && search_Verticale_Road(intersection) != null) {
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

    Road search_Verticale_Road(Intersection start_intersection) {
        if (roads == null)
            return null;
        for (Road road : roads) {
            if (road.getStartIntersection() == start_intersection && road.isVertical())
                return road;
        }
        return null;

    }

    Road search_Horizontal_Road(Intersection start_intersection) {
        if (roads == null)
            return null;
        for (Road road : roads) {
            if (road.getStartIntersection() == start_intersection && road.isHorizontal())
                return road;
        }
        return null;

    }

    public void generate_buildings() {
        Intersection[] next_intersections = new Intersection[2];
        if (intersections == null) {
            return;
        }
        if (this.residences == null)
            residences = new ArrayList<>();
        for (Intersection intersection : this.intersections) {
            next_intersections = get_next_Intersections(intersection);
            int x = intersection.getX() + intersection.getWidth();
            int y = intersection.getY() + intersection.getHeight();
            if (next_intersections[0] != null && next_intersections[1] != null) {
                int width = (int) intersection.distanceTo(next_intersections[0]);
                int height = (int) intersection.distanceTo(next_intersections[1]);
                residences.add(new Residences(x, y, width, height));
            }

        }
    }

    public void generate_Vehicles() {
        for (Road road : roads) {
            for (Lane lane : road.getLanes()) {
                vehicles.addAll(lane.getVehicles());
            }
        }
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
                road.getStartIntersection().getOutgoingRoads().remove(road);
                road.getEndIntersection().getIncomingRoads().remove(road);
                roads.remove(i);
            }
        }
    }

    public void fusion_roads() {
        Iterator<Intersection> iterator = intersections.iterator();
        while (iterator.hasNext()) {
            Intersection intersection = iterator.next();
            if (intersection.getOutgoingRoads().size() == 1 && intersection.getIncomingRoads().size() == 1
                    && ((intersection.getIncomingRoads().get(0).isVertical()
                            && intersection.getOutgoingRoads().get(0).isVertical())
                            || (intersection.getIncomingRoads().get(0).isHorizontal()
                                    && intersection.getOutgoingRoads().get(0).isHorizontal()))) {
                Road incominRoad = intersection.getIncomingRoads().get(0);
                Road outRoad = intersection.getOutgoingRoads().get(0);
                Road road = new Road(incominRoad.getId(), incominRoad.getName(), incominRoad.getStartIntersection(),
                        outRoad.getEndIntersection(), Math.min(incominRoad.getMaxSpeed(), outRoad.getMaxSpeed()),
                        incominRoad.getNumLanes(), null);
                roads.remove(outRoad);
                roads.remove(incominRoad);
                roads.add(road);
                iterator.remove();
            }

        }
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

    void attribute_Paths() {
        if (vehicles == null)
            return;
        for (Vehicles vehicle : vehicles) {
            vehicle.setIntersectionPool(intersections);
            // vehicle.roll();
        }
    }

    public void launch_city() {
        if (timer == null)
            timer = new Timer(100, e -> {
                for (Vehicles vehicle : vehicles) {
                    vehicle.roll();

                }
            });
        timer.start();
    }

    public void attribute_lengths() {
        for (Road road : roads) {
            road.setLength(road.getStartIntersection().distanceTo(road.getEndIntersection()));
        }
    }

    public void genearte_city(int width, int height) {
        //generate_Intersections_and_Roads(width, height);
        //randomise_city();
        ///fusion_roads();
		/// 
		generate_testMap();
        attribute_lengths();
        //generate_buildings();
        //generate_Vehicles();
        attribute_Paths();
        launch_city();
    }

}