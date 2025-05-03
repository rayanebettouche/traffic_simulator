package model.map;

import java.util.*;

public class LaneGroup {
    private Lane leftTurnLane;
    private final List<Lane> straightLanes = new ArrayList<>();
    private Lane rightTurnLane;

    public void setLeftTurnLane(Lane lane) {
        this.leftTurnLane = lane;
    }

    public void setRightTurnLane(Lane lane) {
        this.rightTurnLane = lane;
    }

    public void addStraightLane(Lane lane) {
        this.straightLanes.add(lane);
    }

    public Lane getLeftTurnLane() {
        return leftTurnLane;
    }

    public Lane getRightTurnLane() {
        return rightTurnLane;
    }

    public List<Lane> getStraightLanes() {
        return straightLanes;
    }

    public List<Lane> getAllLanes() {
        List<Lane> all = new ArrayList<>();
        if (leftTurnLane != null)
            all.add(leftTurnLane);
        all.addAll(straightLanes);
        if (rightTurnLane != null)
            all.add(rightTurnLane);
        return all;
    }
}
