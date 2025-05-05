package controller;

import model.vehicle.Vehicle;
import model.simulation.SimulationClock;

import java.util.ArrayList;
import java.util.List;

public class VehicleController {
    private final List<Vehicle> vehicles = new ArrayList<>();
    private final SimulationClock clock;

    public VehicleController(SimulationClock clock) {
        this.clock = clock;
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
}
