package model.traffic;

import java.util.*;

import model.map.Lane;

public class TrafficLightManager {
    List<LightPhase> phases; // List of all traffic light phases
    int currentPhaseIndex; // Index of the current active phase
    double phaseStartTime; // Time when the current phase started

    public TrafficLightManager() {
        this.phases = new ArrayList<>();
        this.currentPhaseIndex = 0;
        this.phaseStartTime = 0.0;
    }

    // Method to update the phase based on simulation time
    public void update(double simulationTime) {
        double phaseDuration = 30.0; // Assume each phase lasts 30 seconds
        if (simulationTime - phaseStartTime > phaseDuration) {
            // Switch to the next phase
            currentPhaseIndex = (currentPhaseIndex + 1) % phases.size();
            phaseStartTime = simulationTime; // Reset the phase start time
        }
    }

    // Method to check if a lane is green (i.e., allowed to pass)
    public boolean isGreen(Lane lane) {
        // LightPhase currentPhase = phases.get(currentPhaseIndex);
        // return currentPhase.greenLanes.contains(lane); // Check if the lane is in the
        // green set
        // TODO: Implement the logic to check if the lane is green based on the current
        // phase
        return true; // Placeholder: always return true for simplicity
    }

    // Method to add a new traffic light phase
    public void addPhase(LightPhase phase) {
        phases.add(phase);
    }
}