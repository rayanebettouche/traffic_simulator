package controller;

import model.map.Lane;
import model.simulation.SimulationClock;
import model.vehicle.Vehicle;

import java.util.ArrayList;
import java.util.List;

public class VehicleController {
    private final List<Vehicle> vehicles = new ArrayList<>();
    private final SimulationClock clock;
    private final PathFinder pathFinder;

    public VehicleController(SimulationClock clock) {
        this.clock = clock;
        this.pathFinder = new PathFinder();
    }

    public void addVehicle(Vehicle v) {
        vehicles.add(v);
    }

    public void updateAll() {
        double dt = clock.getDeltaTime();
        double simTime = clock.getCurrentTime();

        for (Vehicle v : vehicles) {
            v.update(dt, simTime);
        }
    }

    /**
     * create a new vehicle and set its path from startLane to goalLane
     */
    public void spawnVehicle(Lane startLane, Lane goalLane) {
        List<Lane> path = pathFinder.findPath(startLane, goalLane);
        if (path.isEmpty()) {
            System.out.println("cannot find path from " + startLane + " to " + goalLane);
            return;
        }

        Vehicle v = new Vehicle();
        v.setPath(path);
        addVehicle(v);

        System.out.println("new car spawned, length of path" + path.size());
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }
}
