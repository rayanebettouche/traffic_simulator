package model.map;

import java.util.*;
import model.vehicle.Vehicle;

public class Lane {
    private Intersection from;
    private Intersection to;
    private TurnDirection turn;
    private Lane nextLane;
    private List<Vehicle> vehicles = new ArrayList<>();

    public Lane(Intersection from, Intersection to, TurnDirection turn) {
        this.from = from;
        this.to = to;
        this.turn = turn;
    }

    public void setNextLane(Lane nextLane) {
        this.nextLane = nextLane;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public boolean isOccupied() {
        return !vehicles.isEmpty();
    }
}