package model.map;

import java.util.*;

public class RoadSegment extends MapElement {
    private Road parentRoad;
    private final List<Lane> lanes = new ArrayList<>();

    public void setParentRoad(Road road) {
        this.parentRoad = road;
    }

    public Road getParentRoad() {
        return parentRoad;
    }

    public void addLane(Lane lane) {
        lanes.add(lane);
    }

    public List<Lane> getLanes() {
        return lanes;
    }

    @Override
    public String getType() {
        return "RoadSegment";
    }
}
