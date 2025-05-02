package model.map;

import java.util.*;

public class RoadSegment extends MapElement {
    private List<Lane> lanes = new ArrayList<>();

    public List<Lane> getLanes() {
        return lanes;
    }

    @Override
    public String getType() {
        return "RoadSegment";
    }
}