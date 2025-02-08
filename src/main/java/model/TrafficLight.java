package model;

import java.util.Timer;
import java.util.TimerTask;

public class TrafficLight {
    public enum LightState {
        RED, GREEN, YELLOW
    }

    private int id; // Traffic light ID
    private Road road; // Associated road
    private LightState currentState; // Current traffic light state
    private int redDuration; // Duration of red light (milliseconds)
    private int greenDuration; // Duration of green light (milliseconds)
    private int yellowDuration; // Duration of yellow light (milliseconds)
    private Timer timer; // Timer for state switching

    public TrafficLight(int id, Road road, int redDuration, int greenDuration, int yellowDuration) {
        this.id = id;
        this.road = road;
        this.redDuration = redDuration;
        this.greenDuration = greenDuration;
        this.yellowDuration = yellowDuration;
        this.currentState = LightState.RED; // Default state is RED
        this.timer = new Timer();
        startTrafficLightCycle(); // Start the automatic state cycle
    }

    // Get the current traffic light state
    public LightState getCurrentState() {
        return currentState;
    }

    // Switch to the next traffic light state
    private void switchState() {
        switch (currentState) {
            case RED:
                currentState = LightState.GREEN;
                scheduleNextState(greenDuration);
                break;
            case GREEN:
                currentState = LightState.YELLOW;
                scheduleNextState(yellowDuration);
                break;
            case YELLOW:
                currentState = LightState.RED;
                scheduleNextState(redDuration);
                break;
        }
        System.out.println("Traffic Light " + id + " on road " + road.getId() + " switched to " + currentState);
    }

    // Schedule the next state change after a given delay
    private void scheduleNextState(int delay) {
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                switchState();
            }
        }, delay);
    }

    // Start the automatic traffic light cycle
    private void startTrafficLightCycle() {
        scheduleNextState(redDuration); // Start with RED light
    }

    // Stop the traffic light timer (to prevent background execution after program
    // exit)
    public void stopTrafficLight() {
        timer.cancel();
    }
}
