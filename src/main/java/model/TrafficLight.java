package model;

import java.util.Timer;
import java.util.TimerTask;
import java.util.ArrayList;
import java.util.List;

/**
 * The TrafficLight class represents a traffic signal controlling vehicle
 * movement on a road.
 * It automatically cycles between RED, GREEN, and YELLOW states based on
 * specified durations.
 */
public class TrafficLight {

    /**
     * Enum representing the states of the traffic light.
     */
    public enum LightState {
        RED, GREEN, YELLOW
    }

    public enum SignalType {
        STRAIGHT, LEFT, TURN, RIGHT
    }

    /*
     * inner class light for the signal light
     */
    public class Light {
        private int id; // Traffic light ID
        private Road road; // Associated road
        private LightState currentState; // Current traffic light state
        private int redDuration; // Duration of red light (milliseconds)
        private int greenDuration; // Duration of green light (milliseconds)
        private int yellowDuration; // Duration of yellow light (milliseconds)
        private Timer timer; // Timer for state switching
        private SignalType type; // traffic light type

        /**
         * Constructs a TrafficLight with specified durations and starts the automatic
         * cycle.
         * 
         * @param id             Unique identifier for the traffic light
         * @param road           The road associated with this traffic light
         * @param redDuration    Duration of red light in milliseconds
         * @param greenDuration  Duration of green light in milliseconds
         * @param yellowDuration Duration of yellow light in milliseconds
         */
        public Light(SignalType type, int redDuration, int greenDuration, int yellowDuration) {
            this.type = type;
            // this.id = id;
            // this.road = road;
            this.redDuration = redDuration;
            this.greenDuration = greenDuration;
            this.yellowDuration = yellowDuration;
            this.currentState = LightState.RED; // Default state is RED
            this.timer = new Timer();
            startTrafficLightCycle(); // Start the automatic state cycle
        }

        /**
         * Gets the current state of the traffic light.
         * 
         * @return The current LightState (RED, GREEN, or YELLOW)
         */
        public LightState getCurrentState() {
            return currentState;
        }

        /**
         * Switches to the next traffic light state and schedules the next transition.
         */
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
            // System.out.println("Traffic Light " + id + " on road " + road.getId() + "
            // switched to " + currentState);
        }

        /**
         * Schedules the next state transition after a given delay.
         * 
         * @param delay The time in milliseconds before transitioning to the next state
         */
        private void scheduleNextState(int delay) {
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    switchState();
                }
            }, delay);
        }

        /**
         * Starts the automatic cycle of the traffic light, beginning with RED.
         */
        private void startTrafficLightCycle() {
            scheduleNextState(redDuration); // Start with RED light
        }

        public SignalType getType() {
            return this.type;
        }

        /*
         * set the state at the start
         */
        public void setInitialState(LightState state) {
            timer.cancel(); // stop the old timer
            timer = new Timer(); // creat a new timer
            this.currentState = state;
            long delay = 0;
            switch (state) {
                case RED:
                    delay = redDuration;
                    break;
                case GREEN:
                    delay = greenDuration;
                    break;
                case YELLOW:
                    delay = yellowDuration;
                    break;
            }
            scheduleNextState((int) delay);
        }

        public void stopTimer() {
            timer.cancel();
        }
    }

    /*
     * un list for the light
     */
    private List<Light> lights;

    public TrafficLight() {
        lights = new ArrayList<>();
    }

    /**
     * add un light
     * 
     * @param type           type de light
     * @param redDuration    redduration
     * @param yellowDuration yellowDuration
     * @param greenDuration  greenDuration
     */
    public void addLight(SignalType type, int redDuration, int yellowDuration, int greenDuration) {
        lights.add(new Light(type, redDuration, yellowDuration, greenDuration));
    }

    /*
     * get the list of light
     */
    public List<Light> getLights() {
        return lights;
    }

    /**
     * Stops the traffic light timer, preventing further state transitions.
     * This should be called when the simulation ends to release resources.
     */
    public void stopTrafficLight() {
        for (Light light : lights) {
            light.stopTimer();
        }
    }

}
