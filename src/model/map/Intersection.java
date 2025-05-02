package model.map;

import java.util.*;

import model.traffic.TrafficLightManager;

public class Intersection extends MapElement {
    private Map<Direction, LaneGroup> incoming = new EnumMap<>(Direction.class);
    private Map<Direction, LaneGroup> outgoing = new EnumMap<>(Direction.class);
    private TrafficLightManager tlm;

    public Intersection() {
        for (Direction dir : Direction.values()) {
            incoming.put(dir, new LaneGroup());
            outgoing.put(dir, new LaneGroup());
        }
    }

    public void setTrafficLightManager(TrafficLightManager manager) {
        this.tlm = manager;
    }

    public TrafficLightManager getTrafficLightManager() {
        return tlm;
    }

    @Override
    public String getType() {
        return "Intersection";
    }
}
