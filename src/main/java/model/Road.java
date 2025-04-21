package model;

import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

import utils.Direction;
import java.util.ArrayList;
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
    private TrafficLight StarttrafficLight; // Indicates the Traffic light at the start of the road
    private TrafficLight EndtrafficLight; // Indicates the Traffic light at the end of the road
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
        startIntersection.addOutgoingRoad(this);
        endIntersection.addIncomingRoad(this);
        this.length = endIntersection.distanceTo(startIntersection);
        lanes = new ArrayList<>();
        this.numLanes = numLanes;
        segmentize();
        this.EndtrafficLight = buildTrafficLights(endIntersection);
        this.StarttrafficLight = buildTrafficLights(startIntersection);

    }

    public void segmentize() {
        if (lanes == null)
            return;
        for (int i = 1; i <= numLanes; i++) {
            lanes.add(new Lane(this, i));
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
        return (int)length;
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
        return (StarttrafficLight != null || EndtrafficLight != null);
    }

    /**
     * Gets the traffic light at the end of the road.
     * 
     * @return The traffic light object.
     */
    public TrafficLight getendTrafficLight() {
        return EndtrafficLight;
    }

    public TrafficLight getStartTrafficLight(){
        return StarttrafficLight;
    }

    public TrafficLight getTrafficLightForLane(Lane lane) {
        Direction laneDir = lane.getDirection();
        if (!isVertical()) {
            if (laneDir == Direction.WEST) {
                return EndtrafficLight;
            } else if (laneDir == Direction.EAST) {
                return StarttrafficLight;
            }
        } else {
            if (laneDir == Direction.NORTH) {
                return EndtrafficLight;
            } else if (laneDir == Direction.SOUTH) {
                return StarttrafficLight;
            }
        }
        return EndtrafficLight;
    }

    public void setTrafficLights(TrafficLight tlEnd, TrafficLight tlStart) {
        this.EndtrafficLight = tlEnd;
        this.StarttrafficLight = tlStart;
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
            return deltaY > 0 ? Direction.NORTH : Direction.SOUTH;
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
                    Math.min(road1.maxSpeed, road.maxSpeed), road.numLanes, null);
            road1.endIntersection = null;
            road = null;
            road1 = null;
            return res;
        }
        res = new Road(road1.id, road1.name, road.startIntersection, road1.endIntersection,
                Math.min(road1.maxSpeed, road.maxSpeed), road.numLanes, null);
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

    public TrafficLight buildTrafficLights(Intersection inter){
        //get the direction of the lane 
        Direction mainDirection;
        if(inter.equals(endIntersection)){
            //if the trafficlight is creat by the endintersection
            mainDirection = isVertical() ? Direction.SOUTH : Direction.EAST;
        }else{
            mainDirection = isVertical() ? Direction.NORTH : Direction.WEST;
        }
        //get if need left turn 

        boolean hasleft = false;
        boolean hasstraigth = false;
        // different situation for different road
        if(isHorizontal()){
            if(inter.equals(endIntersection)){
                for(Road r : inter.getIncomingRoads()){
                    for(Lane lane : r.getLanes()){
                        if(lane.getDirection() == Direction.NORTH){
                            hasleft = true;
                        }
                    }
                }
                for(Road r : inter.getOutgoingRoads()){
                    for(Lane lane : r.getLanes()){
                        if(lane.getDirection() == Direction.EAST){
                            hasstraigth = true;
                        }
                    }
                }
            }else{
                for(Road r : inter.getOutgoingRoads()){
                    for(Lane lane : r.getLanes()){
                        if(lane.getDirection() == Direction.SOUTH){
                            hasleft = true;
                        }
                    }
                }
                for(Road r : inter.getIncomingRoads()){
                    for(Lane lane : r.getLanes()){
                        if(lane.getDirection() == Direction.WEST){
                            hasstraigth = true;
                        }
                    }
                }
            }
        }else{
            if(inter.equals(endIntersection)){
                for(Road r : inter.getOutgoingRoads()){
                    for(Lane lane : r.getLanes()){
                        if(lane.getDirection() == Direction.EAST){
                            hasleft = true;
                        }
                    }
                }
                for(Road r : inter.getOutgoingRoads()){
                    for(Lane lane : r.getLanes()){
                        if(lane.getDirection() == Direction.SOUTH){
                            hasstraigth = true;
                        }
                    }
                }
            }else{
                for(Road r : inter.getIncomingRoads()){
                    for(Lane lane : r.getLanes()){
                        if(lane.getDirection() == Direction.WEST){
                            hasleft = true;
                        }
                    }
                }
                for(Road r : inter.getIncomingRoads()){
                    for(Lane lane : r.getLanes()){
                        if(lane.getDirection() == Direction.NORTH){
                            hasstraigth = true;
                        }
                    }
                }
            }
        }

        int redDuration = 30000;
        int yellowDuration = 2000;
        int greenDuration = 8000;
        int leftredDuration = 30000;
        int leftgreenDuration = 8000;

        TrafficLight t1 = new TrafficLight();


        // add trafficlight depend on the lane direction
       if(hasleft && hasstraigth){
        t1.addLight(TrafficLight.SignalType.LEFT, leftredDuration, leftgreenDuration, yellowDuration);
        t1.addLight(TrafficLight.SignalType.STRAIGHT, redDuration, greenDuration, yellowDuration);
       }else if(hasleft){
        t1.addLight(TrafficLight.SignalType.LEFT, leftredDuration, leftgreenDuration, yellowDuration);
       }else{
        t1.addLight(TrafficLight.SignalType.STRAIGHT, redDuration, greenDuration, yellowDuration);
       }

        return t1;
    }
}
