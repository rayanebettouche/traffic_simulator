package model;

/**
 * Represents a road in a city traffic simulation.
 * Each road connects two intersections and has properties such as length, speed
 * limit, number of lanes, and traffic lights.
 * 
 * Roads are [one-way] and connect two intersections: a start and an end
 */
public class Road implements Selectable {
    private int id; // Unique identifier for the road
    private String name; // Name of the road
    private Intersection startIntersection; // Starting intersection of the road
    private Intersection endIntersection; // Ending intersection of the road
    private int maxSpeed; // Maximum speed limit on this road in km/h
    private int numLanes; // Number of lanes on this road
    private TrafficLight trafficLight; // Indicates the Traffic light at the end of the road
    private double length; // Length of the road in meters
    private boolean selected; // whether the road is selected
    public final int LANE_WIDTH = 30;// width of the lane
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
        this.numLanes = numLanes;
        this.trafficLight = trafficLight;

        startIntersection.addOutgoingRoad(this);
        endIntersection.addIncomingRoad(this);

        this.length = startIntersection.distanceTo(endIntersection);

    }

    public int getLANE_WIDTH() {
        return LANE_WIDTH;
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
     * Selects the road
     */
    @Override
    public void select() {
        selected = true;
    }

    /**
     * Deselects the road
     */
    @Override
    public void deselect() {
        selected = false;
    }

    /*
     * check if the road is selected
     */
    @Override
    public boolean isSelected() {
        return selected;
    }
    /*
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
        return numLanes * getLANE_WIDTH();
    }
}
