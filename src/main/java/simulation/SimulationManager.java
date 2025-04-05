package simulation;

import java.util.Timer;
import java.util.TimerTask;
import java.util.List;

import model.TrafficLight;
import model.TrafficlightManager;
import model.Vehicules.Vehicles;

public class SimulationManager {
    private long currentTime; // Current simulation time in milliseconds
    private final long tickInterval; // Time interval for each simulation tick in ms
    private Timer timer; // The main timer for the simulation
    private boolean isRunning; // Flag to indicate if the simulation is running

    private final TrafficlightManager trafficlightManager; // Manager for traffic lights
    private final List<Vehicles> vehicles; // List of vehicles in the simulation

    public SimulationManager(TrafficlightManager manager, List<Vehicles> vehicles, long tickInterval) {
        this.trafficlightManager = manager; // Initialize the traffic light manager
        this.vehicles = vehicles; // Initialize the list of vehicles

        this.currentTime = 0; // Initialize current time to 0
        this.isRunning = false; // Set simulation to not running initially
        this.tickInterval = tickInterval; // Set the tick interval

    }

    public void start() {
        if (isRunning)
            return;
        isRunning = true;

        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                tick();
            }
        }, 0, tickInterval);
    }

    private void tick() {
        currentTime += tickInterval;
        System.out.println("[Tick] Time = " + currentTime + "ms");

        // TODO: Add logic to update the simulation state here
        trafficlightManager.update(currentTime);

        for (Vehicles v : vehicles) {
            v.update(currentTime); // 让每辆车做决策
        }
    }

    public void stop() {
        if (timer != null)
            timer.cancel();
        isRunning = false;
    }

    public long getCurrentTime() {
        return currentTime;
    }
}
