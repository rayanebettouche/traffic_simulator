package model.simulation;

public class SimulationClock {
    private double currentTime = 0.0; // current time in seconds
    private double deltaTime = 0.1; // time step

    public void advanceTime() {
        currentTime += deltaTime;
    }

    public double getCurrentTime() {
        return currentTime;
    }

    public double getDeltaTime() {
        return deltaTime;
    }

    public void setDeltaTime(double dt) {
        this.deltaTime = dt;
    }

    public void reset() {
        currentTime = 0.0;
    }
}
