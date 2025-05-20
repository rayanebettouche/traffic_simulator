package model;

import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import utils.Direction;
import utils.Direction;

import java.util.List;
import java.util.Set;
import javax.swing.DropMode;

/**
 * Represents a road in a city traffic simulation.
 * Each road connects two intersections and has properties such as length, speed
 * limit, number of lanes, and traffic lights.
 * 
 * Roads are [one-way] and connect two intersections: a start and an end
 */
public class Road implements Selectable, Serializable{
    private int id; // Unique identifier for the road
    private String name; // Name of the road
    private Intersection startIntersection; // Starting intersection of the road
    private Intersection endIntersection; // Ending intersection of the road
    private int maxSpeed; // Maximum speed limit on this road in km/h
    private int numLanes; // Number of lanes on this road
    private TrafficLight startTrafficLight; // Indicates the Traffic light at the start of the road

    private TrafficLight endTrafficLight;
    private double length; // Length of the road in meters
    private ArrayList<Lane> lanes;// lanes
    private boolean selected = false; // is the road selected with the mouse
    private int directLanes;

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
            int numLanes, int directLanes, TrafficLight trafficLight) {
        this.id = id;
        this.name = name;
        this.startIntersection = startIntersection;
        this.endIntersection = endIntersection;
        this.maxSpeed = maxSpeed;
        this.length = startIntersection.distanceTo(endIntersection);
        lanes = new ArrayList<>();
        this.numLanes = numLanes;
        this.directLanes = directLanes;
        createLane();
        this.endTrafficLight = buildTrafficLights(endIntersection);
        this.startTrafficLight = buildTrafficLights(startIntersection);
    }

    public void createLane() {
        if (lanes == null)
            return;
        for (int i = 1; i <= directLanes; i++) {
            Lane lane = new Lane(this, i, startIntersection, endIntersection);
            lanes.add(lane);
        }
        for (int i = directLanes + 1; i <= numLanes; i++) {
            Lane lane = new Lane(this, i, endIntersection, startIntersection);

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

    public TrafficLight getStartTrafficLight() {
        return startTrafficLight;
    }

    public void setStartTrafficLight(TrafficLight startTrafficLight) {
        this.startTrafficLight = startTrafficLight;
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
        return (endTrafficLight != null || startTrafficLight != null);
    }

    /**
     * Gets the traffic light at the end of the road.
     * 
     * @return The traffic light object.
     */
    public TrafficLight getendTrafficLight() {
        return endTrafficLight;
    }

    public TrafficLight getTrafficLightForLane(Lane lane) {
        if (lane.getEndIntersection() == startIntersection)
            return startTrafficLight;
        return endTrafficLight;
    }

    public void setendTrafficLights(TrafficLight tl) {
        this.endTrafficLight = tl;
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

    public List<Lane> getOtherLanes(Lane lane) {
        List<Lane> otherLanes = new ArrayList<>();
        for (Lane l : lanes) {
            if (l.equals(lane)) {
                continue;
            }
            if (lane.getDirection() == l.getDirection()) {
                otherLanes.add(l);
            }
        }
        return otherLanes;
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

    public void addLane(Lane lane) {
        lanes.add(lane);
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

    public TrafficLight buildTrafficLights(Intersection inter) {
        // get the Direction of the lane
        Direction mainDirection = null;
        if (inter == endIntersection)
            mainDirection = this.getLanes().get(0).getDirection();
        else if (inter == startIntersection)
            mainDirection = this.getLanes().get(numLanes - 1).getDirection();
        // get if need left turn
        boolean hasleft = false;
        boolean hasstraigth = false;
        boolean hasright = false;
        // different situation for different road

        for (Road r : inter.getOtherRoads(this)) {
            switch (mainDirection) {
                case NORTH:
                    if (r.hasDirection(Direction.NORTH)) {
                        hasstraigth = true;
                    }
                    if (r.hasDirection(Direction.WEST)) {
                        hasleft = true;
                    }
                    if (r.hasDirection(Direction.EAST)) {
                        hasright = true;
                    }

                    break;

                case SOUTH:
                    if (r.hasDirection(Direction.SOUTH)) {
                        hasstraigth = true;
                    }
                    if (r.hasDirection(Direction.EAST)) {
                        hasleft = true;
                    }
                    if (r.hasDirection(Direction.WEST)) {
                        hasright = true;
                    }

                    break;

                case WEST:
                    if (r.hasDirection(Direction.WEST)) {
                        hasstraigth = true;
                    }
                    if (r.hasDirection(Direction.SOUTH)) {
                        hasleft = true;
                    }
                    if (r.hasDirection(Direction.NORTH)) {
                        hasright = true;
                    }
                    break;

                case EAST:
                    if (r.hasDirection(Direction.EAST)) {
                        hasstraigth = true;
                    }
                    if (r.hasDirection(Direction.NORTH)) {
                        hasleft = true;
                    }
                    if (r.hasDirection(Direction.SOUTH)) {
                        hasright = true;
                    }
                    break;

                default:
                    break;
            }
        }

        int redDuration = 15000;
        int yellowDuration = 2000;
        int greenDuration = 13000;
        int leftredDuration = 30000;
        int leftgreenDuration = 13000;
        int rightgreenDuration = 13000;
        int rightredDuration = 13000;

        TrafficLight t1 = new TrafficLight();

        // add trafficlight depend on the lane Direction
        if (hasleft)
            t1.addLight(TrafficLight.SignalType.LEFT, leftredDuration, leftgreenDuration, yellowDuration);
        if (hasright)
            t1.addLight(TrafficLight.SignalType.STRAIGHT, rightredDuration, rightgreenDuration, yellowDuration);
        if (hasstraigth)
            t1.addLight(TrafficLight.SignalType.STRAIGHT, redDuration, greenDuration, yellowDuration);

        return t1;
    }

    boolean hasDirection(Direction direction) {
        for (Lane lane : lanes) {
            if (lane.getDirection() == direction)
                return true;
        }
        return false;
    }

    /**
     * Gets the direction of the road.
     * 
     * @return le direction de road 
     */
    public Direction getDirection() {
        int deltaX = endIntersection.getX() - startIntersection.getX();
        int deltaY = endIntersection.getY() - startIntersection.getY();
        
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            return deltaX > 0 ? Direction.EAST : Direction.WEST;
        } else {
            return deltaY < 0 ? Direction.NORTH : Direction.SOUTH;
        }
    }

    
}
