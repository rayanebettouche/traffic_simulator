package model;

import java.lang.reflect.Array;
import java.util.ArrayList;

/**
 * Represents a road in a city traffic simulation.
 * Each road connects two intersections and has properties such as length, speed
 * limit, number of lanes, and traffic lights.
 * 
 * Roads are [one-way] and connect two intersections: a start and an end
 */
public class Road {
    private int id; // Unique identifier for the road
    private String name; // Name of the road
    private Intersection startIntersection; // Starting intersection of the road
    private Intersection endIntersection; // Ending intersection of the road
    private int maxSpeed; // Maximum speed limit on this road in km/h
    private int numLanes; // Number of lanes on this road
    private TrafficLight trafficLight; // Indicates the Traffic light at the end of the road
    private double length; // Length of the road in meters
    private ArrayList<Lane> lanes;// lanes

    public boolean isVertical;// to know if the road will be placed vertically(for the view)

    /**
     * Constructs a road with specified attributes.
     * 
     * @param id                Unique identifier for the road.
     * @param name              Name of the road.
     * @param startIntersection The intersection where the road starts.
     * @param endIntersection   The intersection where the road ends.
     * @param maxSpeed          The maximum allowed speed on this road.
     * @param numLanes          The number of lanes on this road.
     * @param trafficLight      Indicates whether the road has a traffic light at
     *                          the end.
     *
     */
    public Road(int id, String name, Intersection startIntersection, Intersection endIntersection, int maxSpeed,
            int numLanes, TrafficLight trafficLight) {
        this.id = id;
        this.name = name;
        this.startIntersection = startIntersection;
        this.endIntersection = endIntersection;
        this.maxSpeed = maxSpeed;
        this.trafficLight = trafficLight;
        startIntersection.addOutgoingRoad(this);
        endIntersection.addIncomingRoad(this);
        this.length = calculate_length();
        lanes = new ArrayList<>();
        this.numLanes = numLanes;
        segmentize();

    }

    public void segmentize() {
        if (lanes == null)
            return;
        for (int i = 1; i <= numLanes; i++) {
            lanes.add(new Lane(this, i));
        }
    }

    public int calculate_length() {
        if (isVertical()) {
            return endIntersection.getY() - (startIntersection.getY() + startIntersection.getHeight());
        }
        return endIntersection.getX() - (startIntersection.getX() + startIntersection.getWidth());
    }

    /**
     * Gets the unique identifier of the road.
     * 
     * @return The road ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the name of the road.
     * 
     * @return The road name.
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the starting intersection of the road.
     * 
     * @return The start intersection.
     */
    public Intersection getStartIntersection() {
        return startIntersection;
    }

    /**
     * Gets the ending intersection of the road.
     * 
     * @return The end intersection.
     */
    public Intersection getEndIntersection() {
        return endIntersection;
    }

    /**
     * Gets the length of the road in meters.
     * 
     * @return The road length.
     */
    public double getLength() {
        return length;
    }

    /**
     * Gets the maximum speed limit of the road.
     * 
     * @return The maximum speed in km/h.
     */
    public int getMaxSpeed() {
        return maxSpeed;
    }

    /**
     * Gets the number of lanes on the road.
     * 
     * @return The number of lanes.
     */
    public int getNumLanes() {
        return numLanes;
    }

    /**
     * Checks if the road has a traffic light at the end intersection.
     * 
     * @return True if there is a traffic light, otherwise false.
     */
    public boolean hasTrafficLight() {
        return trafficLight != null;
    }

    /**
     * Gets the traffic light at the end of the road.
     * 
     * @return The traffic light object.
     */
    public TrafficLight getTrafficLight() {
        return trafficLight;
    }

    public void setTrafficLight(TrafficLight trafficLight) {
        this.trafficLight = trafficLight;
    }

    /**
     * Gets the direction of the road.
     * 
     * @return 1 if the road is horizontal, -1 if vertical
     */
    public int getDirection() {
        return startIntersection.getX() == endIntersection.getX() ? 1 : -1;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true; // Same reference
        if (obj == null || getClass() != obj.getClass())
            return false;
        Road road = (Road) obj;
        return road.id == id;
    }

    /**
     * @return if is the road vertical
     */
    public boolean isVertical() {
        return this.startIntersection.getX() == this.getEndIntersection().getX();// indicates if the road is vertical
    }

    /**
     * @return if is the road horizontal
     */
    public boolean isHorizontal() {
        return this.startIntersection.getY() == this.getEndIntersection().getY();// indicates if the road is horizontal
    }

    /**
     * @return returns the width of the road
     */
    public int getWidth() {
        return numLanes * Lane.getLANE_WIDTH();

    }

    public void setLength(double length) {
        this.length = length;
        for (Lane lane : lanes)
            lane.setLength((int) length);
    }

    public ArrayList<Lane> getLanes() {
        return lanes;
    }

    public void setLanes(ArrayList<Lane> lanes) {
        this.lanes = lanes;
    }
}
