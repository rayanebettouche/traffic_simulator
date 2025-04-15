package model;

import java.lang.reflect.Array;
import java.util.ArrayList;

import utils.Direction;
import java.util.ArrayList;
import java.util.List;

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
    private ArrayList<Lane> lanes;// lanes

    private boolean selected = false; // is the road selected with the mouse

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
        this.length = startIntersection.distanceTo(endIntersection);
        lanes = new ArrayList<>();
        this.numLanes = numLanes;
        segmentize();

    }

    public void segmentize() {
        if (lanes == null)
            return;
        for (int i = 1; i <= numLanes; i++) {
            Lane lane = new Lane(this, i);
            lane.setDirection(getDirection());
            lanes.add(lane);
        }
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
    public int getLength() {
        return (int) length;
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

    /*
     * public void setTrafficLight(TrafficLight trafficLight) {
     * if (trafficLight == null) {
     * this.trafficLight = buildTrafficLights();
     * }
     * this.trafficLight = trafficLight;
     * }
     */

    /**
     * Gets the direction of the road.
     * 
     * @return le direction de road
     */
    public Direction getDirection() {
        int deltaX = endIntersection.getX() - startIntersection.getX();
        int deltaY = endIntersection.getY() - startIntersection.getY();
		//System.out.println("Road direction ->");
		//System.out.println("debut x: " + this.getStartIntersection().getX() +" fin x: " + this.getEndIntersection().getX());
		//System.out.println("debut y: " + this.getStartIntersection().getY() +" fin y: " + this.getEndIntersection().getY());
		//System.out.println("x: " + deltaX + " -- y: " + deltaY);
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            return deltaX > 0 ? Direction.EAST : Direction.WEST;
        } else {
            return deltaY < 0 ? Direction.NORTH : Direction.SOUTH;
        }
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

    public static Road fusion(Road road, Road road1) {
        if (road == null)
            return null;
        if (road1.isVertical() && road.isHorizontal() || road1.isHorizontal() && road.isVertical())
            return null;
        if (road.startIntersection != road1.endIntersection || road.endIntersection != road1.startIntersection)
            return null;
        Road res = null;
        if (road.startIntersection == road1.endIntersection) {
            res = new Road(road1.id, road1.name, road1.startIntersection, road.endIntersection,
                    Math.min(road1.maxSpeed, road.maxSpeed), road.numLanes, road.trafficLight);
            road1.endIntersection = null;
            road = null;
            road1 = null;
            return res;
        }
        res = new Road(road1.id, road1.name, road.startIntersection, road1.endIntersection,
                Math.min(road1.maxSpeed, road.maxSpeed), road.numLanes, road.trafficLight);
        road.endIntersection = null;
        road = null;
        road1 = null;
        return res;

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
        return numLanes * Lane.getLANE_WIDTH();
    }

    public void setLength(double length) {
        this.length = length;
    }

    public ArrayList<Lane> getLanes() {
        return lanes;
    }

    public void setLanes(ArrayList<Lane> lanes) {
        this.lanes = lanes;
    }

    public int getX() {
        if (endIntersection.getX() == startIntersection.getX())
            return startIntersection.getX();
        if (endIntersection.getX() > startIntersection.getX())
            return startIntersection.getX() + startIntersection.getWidth();
        return endIntersection.getX() + endIntersection.getWidth();
    }

    public int getY() {
        if (endIntersection.getY() == startIntersection.getY())
            return startIntersection.getY();
        if (endIntersection.getY() > startIntersection.getY())
            return startIntersection.getY() + startIntersection.getHeight();
        return endIntersection.getY() + endIntersection.getHeight();
    }

    /*
     * public TrafficLight buildTrafficLights() {
     * // get the number of the road at the end intersection
     * int numroad = endIntersection.getOutgoingRoads().size();
     * 
     * int redDuration = 5000;
     * int yellowDuration = 2000;
     * int greenDuration = 5000;
     * 
     * TrafficLight t1 = new TrafficLight();
     * 
     * if (numroad == 4) {
     * t1.addLight(TrafficLight.SignalType.LEFT, redDuration, yellowDuration,
     * greenDuration);
     * t1.addLight(TrafficLight.SignalType.STRAIGHT, redDuration, yellowDuration,
     * greenDuration);
     * } else if (numroad == 3) {
     * Direction currentDir = this.getDirection();
     * 
     * // direction of other road
     * Direction leftDir = null, straightDir = currentDir, rightDir = null;
     * 
     * switch (currentDir) {
     * case EAST:
     * leftDir = Direction.NORTH;
     * rightDir = Direction.SOUTH;
     * break;
     * case WEST:
     * leftDir = Direction.SOUTH;
     * rightDir = Direction.NORTH;
     * break;
     * case NORTH:
     * leftDir = Direction.WEST;
     * rightDir = Direction.EAST;
     * break;
     * case SOUTH:
     * leftDir = Direction.EAST;
     * rightDir = Direction.WEST;
     * break;
     * }
     * 
     * // check the direction of the outcoming road
     * boolean hasLeft = false, hasStraight = false, hasRight = false;
     * for (Road r : outgoing) {
     * Direction d = r.getDirection();
     * if (d == leftDir) {
     * hasLeft = true;
     * } else if (d == straightDir) {
     * hasStraight = true;
     * } else if (d == rightDir) {
     * hasRight = true;
     * }
     * }
     * 
     * // add different type de light
     * if (hasLeft && hasStraight) { // left and straight
     * t1.addLight(TrafficLight.SignalType.LEFT, redDuration, yellowDuration,
     * greenDuration);
     * t1.addLight(TrafficLight.SignalType.STRAIGHT, redDuration, yellowDuration,
     * greenDuration);
     * } else if (hasLeft && hasRight) { // T intersection
     * t1.addLight(TrafficLight.SignalType.LEFT, redDuration, yellowDuration,
     * greenDuration);
     * t1.addLight(TrafficLight.SignalType.RIGHT, redDuration, yellowDuration,
     * greenDuration);
     * } else if (hasStraight && hasRight) { // right and straight
     * t1.addLight(TrafficLight.SignalType.STRAIGHT, redDuration, yellowDuration,
     * greenDuration);
     * } else {
     * // if don't konw the type
     * t1.addLight(TrafficLight.SignalType.STRAIGHT, redDuration, yellowDuration,
     * greenDuration);
     * }
     * } else {
     * // the other situation+
     * t1.addLight(TrafficLight.SignalType.STRAIGHT, redDuration, yellowDuration,
     * greenDuration);
     * }
     * 
     * return t1;
     * }
     */
}
