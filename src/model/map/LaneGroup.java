package model.map;

import java.util.*;

public class LaneGroup {
    private Lane leftTurnLane;
    private List<Lane> straightLanes = new ArrayList<>();
    private Lane rightTurnLane;

    public void setLeftTurnLane(Lane lane) {
        this.leftTurnLane = lane;
    }

    public void addStraightLane(Lane lane) {
        this.straightLanes.add(lane);
    }

    public void setRightTurnLane(Lane lane) {
        this.rightTurnLane = lane;
    }
}