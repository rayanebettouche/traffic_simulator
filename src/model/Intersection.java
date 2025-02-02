package model;

import java.util.List;
import java.util.ArrayList;

/**
 * Represents an intersection in the road network.
 * Each intersection has a unique ID, a name, and maintains lists
 * of incoming and outgoing roads.
 */
public class Intersection {
    private int id; // Unique identifier for the intersection
    private String name; // Name of the intersection
    private double x, y; // Coordinates of the intersection on a 2D plane
    private List<Road> incomingRoads; // List of roads leading into the intersection
    private List<Road> outgoingRoads; // List of roads leading out of the intersection

    /**
     * Constructs an intersection with a given ID and name.
     * 
     * @param id   The unique identifier of the intersection.
     * @param name The name of the intersection.
     */
    public Intersection(int id, String name, double x, double y) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
        this.incomingRoads = new ArrayList<>();
        this.outgoingRoads = new ArrayList<>();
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
    }

    /**
     * Adds an outgoing road to the intersection.
     * 
     * @param road The road leading out of the intersection.
     */
    public void addOutgoingRoad(Road road) {
        outgoingRoads.add(road);
    }
}
