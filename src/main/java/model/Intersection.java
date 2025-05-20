package model;

import model.Vehicules.Vehicles;
import java.util.List;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * Represents an intersection in the road network.
 * Each intersection has a unique ID, a name, and maintains lists
 * of incoming and outgoing roads.
 */
public class Intersection implements Selectable, Serializable{
    private int id; // Unique identifier for the intersection
    private String name; // Name of the intersection
    private int x, y; // Coordinates of thes intersection on a 2D plane
    private int width;
    private int height;
    private List<Road> roads;
    private List<Lane> incomingLanes; // List of roads leading into the intersection
    private List<Lane> outgoingLanes; // List of roads leading out of the intersection
    private List<Vehicles> waitingcar; // List of car waiting in the intersection
    private TrafficlightManager trafficlightManager; // the trafficlightManager

    private int weight = 1; // represents probability to be attributed as a target intersection.

    private boolean selected = false; // is the road selected with the mouse

    /**
     * Constructs an intersection with a given ID and name.
     * 
     * @param id   The unique identifier of the intersection.
     * @param name The name of the intersection.
     * @param x    The x-coordinate of the intersection.
     * @param y    The y-coordinate of the intersection.
     */
    public Intersection(int id, String name, int x, int y) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
        this.incomingLanes = new ArrayList<>();
        this.outgoingLanes = new ArrayList<>();
        this.roads = new ArrayList<>();
        this.waitingcar = new ArrayList<>();
    }

    /**
     * Constructs an intersection with predefined incoming and outgoing roads.
     * 
     * @param id            The unique identifier of the intersection.
     * @param name          The name of the intersection.
     * @param incomingRoads List of incoming roads.
     * @param outgoingRoads List of outgoing roads.
     */
    public Intersection(int id, String name, List<Lane> incomingLanes, List<Lane> outgoingLanes, List<Road> roads) {
        this.id = id;
        this.name = name;
        this.incomingLanes = incomingLanes;
        this.outgoingLanes = outgoingLanes;
        this.roads = roads;
    }

    public Intersection(int id, String name, int x, int y, int width, int height) {
        this(width, name, x, y);
        this.width = width;
        this.height = height;
    }

    /**
     * Calculates the distance between two intersections.
     * 
     * @param other The intersection to calculate the distance to.
     * @return The distance between this intersection and the other.
     */
    public int distanceTo(Intersection other) {
        if (this.y == other.y) {
            if (other.x > this.x) {
                return other.x - (this.x + this.getWidth());
            } else {
                return this.x - (other.x + other.getWidth());
            }
        } else {
            if (other.x == this.x) {
                if (other.y > this.y) {
                    return other.y - (this.y + this.getHeight());
                } else {
                    return this.y - (other.y + other.getHeight());
                }
            }
        }
        return 0;
    }

    void Remove(Road road) {
        for (Lane lane : road.getLanes()) {
            if (!incomingLanes.remove(lane))
                outgoingLanes.remove(lane);
        }
    }

    /**
     * Gets the y-coordinate of the intersection.
     * 
     * @return The y-coordinate of the intersection.
     */
    public int getY() {
        return y;
    }

    /**
     * Gets the x-coordinate of the intersection.
     * 
     * @return The x-coordinate of the intersection.
     */
    public int getX() {
        return x;
    }

    /**
     * Gets the ID of the intersection.
     * 
     * @return The unique ID of the intersection.
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the name of the intersection.
     * 
     * @return The name of the intersection.
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the list of roads leading into the intersection.
     * 
     * @return A list of incoming roads.
     */
    public List<Lane> getIncomingLanes() {
        return incomingLanes;
    }

    /**
     * Gets the list of roads leading out of the intersection.
     * 
     * @return A list of outgoing roads.
     */
    public List<Lane> getOutgoingLanes() {
        return outgoingLanes;
    }

    /**
     * Adds an incoming road to the intersection.
     * 
     * @param road The road leading into the intersection.
     */
    public void addIncomingLane(Lane lane) {
        incomingLanes.add(lane);
    }

    /**
     * Adds an outgoing road to the intersection.
     * 
     * @param road The road leading out of the intersection.
     */
    public void addOutgoingLane(Lane lane) {
        outgoingLanes.add(lane);

    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public TrafficlightManager getTrafficlightManager() {
        return trafficlightManager;
    }

    public void setTrafficlightManager(TrafficlightManager manager) {
        this.trafficlightManager = manager;
    }

    /*
     * add waiting car
     */
    public void addWaitingcar(Vehicles vehicle) {
        waitingcar.add(vehicle);
    }

    /**
     * Gets the weight of the intersection
     * 
     * @return weight of the car
     */
    public int getWeight() {
        return weight;
    }

    /*
     * pass the car
     */
    public void handlePriority() {
        if (waitingcar.isEmpty()) { // if there is no car in the intersection
            return;
        }
        for (Vehicles vehicle : new ArrayList<>(waitingcar)) { // for all the wait car
            if (canMove(vehicle)) {
                // vehicle.roll();
                waitingcar.remove(vehicle);
                break;
            }
        }
    }

    /*
     * rules of pass the car
     */

    public boolean canMove(Vehicles vehicle) {
        for (Vehicles other : waitingcar) {
            if (other == vehicle)
                continue;

            if (other.isAmbulanceVehicle() && !vehicle.isAmbulanceVehicle()) { // the ambulance go first
                return false;
            }
            if (vehicle.isComingFromRight(other)) { // let the right car go first
                return false;
            }
            if (vehicle.isTurningLeft() && other.isGoingStraight()) { // let the straight car go first
                return false;
            }
        }
        return true;
    }

    /*
     * get the list of wait car
     */
    public List<Vehicles> getWaitingcar() {
        return waitingcar;
    }

    /*
     * select the intersection
     */
    @Override
    public void select() {
        selected = true;
    }

    /*
     * deselect the intersection
     */
    @Override
    public void deselect() {
        selected = false;
    }

    /*
     * check if the intersection is selected
     */
    @Override
    public boolean isSelected() {
        return selected;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public java.awt.Point getCenter() {
        return new java.awt.Point(x + width, y + height);
    }

    public List<Road> getRoads() {
        return roads;
    }

    public void setRoads(List<Road> roads) {
        this.roads = roads;
    }

    public ArrayList<Road> getOtherRoads(Road road) {
        ArrayList<Road> result = new ArrayList<>();
        if (roads.contains(road)) {
            for (Road r : roads) {
                if (r != road)
                    result.add(r);
            }
        }
        return result;
    }
}