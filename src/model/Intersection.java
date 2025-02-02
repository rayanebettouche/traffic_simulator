package model;

import java.util.List;
import java.util.ArrayList;

public class Intersection {
    private int id;
    private String name;
    private List<Road> incomingRoads;
    private List<Road> outgoingRoads;
    // private List<TrafficLight> trafficLights;

    public Intersection(int id, String name) {
        this.id = id;
        this.name = name;
        incomingRoads = new ArrayList<>();
        outgoingRoads = new ArrayList<>();
    }

    public Intersection(int id, String name, List<Road> incomingRoads, List<Road> outgoingRoads) {
        this.id = id;
        this.name = name;
        this.incomingRoads = incomingRoads;
        this.outgoingRoads = outgoingRoads;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Road> getIncomingRoads() {
        return incomingRoads;
    }

    public List<Road> getOutgoingRoads() {
        return outgoingRoads;
    }

    public void addIncomingRoad(Road road) {
        incomingRoads.add(road);
    }

    public void addOutgoingRoad(Road road) {
        outgoingRoads.add(road);
    }

}
