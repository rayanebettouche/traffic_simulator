package model;

import model.Vehicules.Vehicles;
import java.util.List;
import java.util.ArrayList;

/**
 * Represents an intersection in the road network.
 * Each intersection has a unique ID, a name, and maintains lists
 * of incoming and outgoing roads.
 */
public class Intersection implements Selectable {
    private int id; // Unique identifier for the intersection
    private String name; // Name of the intersection
    private int x, y; // Coordinates of thes intersection on a 2D plane

    private List<Road> incomingRoads; // List of roads leading into the intersection
    private List<Road> outgoingRoads; // List of roads leading out of the intersection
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
        this.incomingRoads = new ArrayList<>();
        this.outgoingRoads = new ArrayList<>();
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
    public Intersection(int id, String name, List<Road> incomingRoads, List<Road> outgoingRoads) {
        this.id = id;
        this.name = name;
        this.incomingRoads = incomingRoads;
        this.outgoingRoads = outgoingRoads;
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
                // System.out.println("je suis dans le cas ou les intersections sont bien
                // ordonne la width est : "
                // + this.getWidth());
                return other.x - (this.x + this.getWidth());

            } else {
                // System.out.println(
                // "je suis dans le cas ou les intersections sont inverse la width est : " +
                // other.getWidth());

                return this.x - (other.x + other.getWidth());
            }
        } else {
            if (other.x == this.x) {
                if (other.y > this.y) {
                    // System.out.println("je suis dans le cas ou les intersections sont bien
                    // ordonne la width est : "
                    // + this.getHeight());
                    return other.y - (this.y + this.getHeight());
                } else {
                    // System.out.println("je suis dans le cas ou les intersections sont bien
                    // ordonne la width est : "
                    // + other.getHeight());
                    return this.y - (other.y + other.getHeight());
                }
            }
        }
        return 0;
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
    public List<Road> getIncomingRoads() {
        return incomingRoads;
    }

    /**
     * Gets the list of roads leading out of the intersection.
     * 
     * @return A list of outgoing roads.
     */
    public List<Road> getOutgoingRoads() {
        return outgoingRoads;
    }

    /**
     * Adds an incoming road to the intersection.
     * 
     * @param road The road leading into the intersection.
     */
    public void addIncomingRoad(Road road) {
        incomingRoads.add(road);
        System.out.println("incoming added " + id + " Road id :" + road.getId());
    }

    /**
     * Adds an outgoing road to the intersection.
     * 
     * @param road The road leading out of the intersection.
     */
    public void addOutgoingRoad(Road road) {
        outgoingRoads.add(road);
        System.out.println("outgoing added " + id + " Road id :" + road.getId());

    }

    public int getWidth() {
        int width = 0;
        for (Road road : outgoingRoads) {
            if (road.isVertical()) {
                width = road.getWidth();
                break;
            }
        }
        if (width == 0) {
            for (Road road : incomingRoads) {
                if (road.isVertical()) {
                    width = road.getWidth();
                    break;
                }
            }
        }

        return width;
    }

    public int getHeight() {
        int height = 0;
        for (Road road : outgoingRoads) {
            if (road.isHorizontal()) {
                height = road.getWidth();
                break;
            }
        }
        if (height == 0) {
            for (Road road : incomingRoads) {
                if (road.isHorizontal()) {
                    height = road.getWidth();
                    break;
                }
            }
        }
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
}
