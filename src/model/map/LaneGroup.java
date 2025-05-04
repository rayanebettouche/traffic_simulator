package model.map;

import java.util.ArrayList;
import java.util.List;

public class LaneGroup {
    private List<Lane> leftTurnLanes = new ArrayList<>();
    private List<Lane> straightLanes = new ArrayList<>();
    private List<Lane> rightTurnLanes = new ArrayList<>();

    // Getter and Setter for leftTurnLanes
    public List<Lane> getLeftTurnLanes() {
        return leftTurnLanes;
    }

    public void setLeftTurnLanes(List<Lane> leftTurnLanes) {
        this.leftTurnLanes = leftTurnLanes;
    }

    // Getter and Setter for straightLanes
    public List<Lane> getStraightLanes() {
        return straightLanes;
    }

    public void addStraightLane(Lane lane) {
        straightLanes.add(lane);
    }

    // Getter and Setter for rightTurnLanes
    public List<Lane> getRightTurnLanes() {
        return rightTurnLanes;
    }

    public void setRightTurnLanes(List<Lane> rightTurnLanes) {
        this.rightTurnLanes = rightTurnLanes;
    }

    // Methods to add lanes to specific categories
    public void addLeftTurnLane(Lane lane) {
        leftTurnLanes.add(lane);
    }

    public void addRightTurnLane(Lane lane) {
        rightTurnLanes.add(lane);
    }

    // Utility methods
    public int totalLanes() {
        return leftTurnLanes.size() + straightLanes.size() + rightTurnLanes.size();
    }

    public Lane getFirstLeftTurnLane() {
        return leftTurnLanes.isEmpty() ? null : leftTurnLanes.get(0);
    }

    public Lane getFirstRightTurnLane() {
        return rightTurnLanes.isEmpty() ? null : rightTurnLanes.get(0);
    }

    public Lane getFirstStraightLane() {
        return straightLanes.isEmpty() ? null : straightLanes.get(0);
    }

    public List<Lane> getAllLanes() {
        List<Lane> allLanes = new ArrayList<>();
        allLanes.addAll(leftTurnLanes);
        allLanes.addAll(straightLanes);
        allLanes.addAll(rightTurnLanes);
        return allLanes;
    }
}
