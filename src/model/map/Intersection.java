package model.map;

import java.util.*;

import model.traffic.TrafficLightManager;

public class Intersection extends MapElement {
    private final Map<Direction, LaneGroup> incoming = new EnumMap<>(Direction.class);
    private final Map<Direction, LaneGroup> outgoing = new EnumMap<>(Direction.class);
    private final Set<Road> connectedRoads = new HashSet<>();
    private TrafficLightManager tlm;

    public Intersection() {
        for (Direction d : Direction.values()) {
            incoming.put(d, new LaneGroup());
            outgoing.put(d, new LaneGroup());
        }
    }

    public Map<Direction, LaneGroup> getIncoming() {
        return incoming;
    }

    public Map<Direction, LaneGroup> getOutgoing() {
        return outgoing;
    }

    public void setTrafficLightManager(TrafficLightManager tlm) {
        this.tlm = tlm;
    }

    public TrafficLightManager getTrafficLightManager() {
        return tlm;
    }

    public void addConnectedRoad(Road r) {
        connectedRoads.add(r);
    }

    public Set<Road> getConnectedRoads() {
        return connectedRoads;
    }

    @Override
    public String getType() {
        return "Intersection";
    }
}
