package model.map;

import java.util.*;

import model.vehicle.Vehicle;

public class Lane {
    private final Intersection from;
    private final Intersection to;
    private TurnDirection turn;
    private Lane nextLane;
    // Note: nextLane is only used to assist in TurnDirection deduction during
    // construction.
    // In runtime, vehicles use their own path for movement and do not rely on
    // nextLane.

    private final List<Vehicle> vehicles = new ArrayList<>();
    private final Road parentRoad;

    public Lane(Intersection from, Intersection to, TurnDirection turn, Road parentRoad) {
        this.from = from;
        this.to = to;
        this.turn = turn;
        this.parentRoad = parentRoad;
    }

    public Intersection getFrom() {
        return from;
    }

    public Intersection getTo() {
        return to;
    }

    public TurnDirection getTurnDirection() {
        return turn;
    }

    public void setNextLane(Lane nextLane) {
        this.nextLane = nextLane;
    }

    public Lane getNextLane() {
        return nextLane;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public void setTurnDirection(TurnDirection turn) {
        this.turn = turn;
    }

    public Road getParentRoad() {
        return parentRoad;
    }

    public boolean isOccupied() {
        return !vehicles.isEmpty();
    }

    public double getLength() {
        // TODO
        return parentRoad.getPathCells().size() * 40; // Assuming each cell is 10 meters long for now
    }
}
