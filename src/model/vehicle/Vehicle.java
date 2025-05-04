package model.vehicle;

import model.map.Lane;
import model.traffic.TrafficLightManager;

public class Vehicle {
    private Lane currentLane;

    // Check if the vehicle can move based on the traffic signal
    public void move(double simulationTime, TrafficLightManager tlm) {
        if (tlm.isGreen(currentLane)) {
            // If the lane is green, the vehicle can move
            System.out.println("Vehicle moving in lane: " + currentLane);
        } else {
            // If the lane is red, the vehicle stops
            System.out.println("Vehicle stopped in lane: " + currentLane);
        }
    }

    public void setCurrentLane(Lane lane) {
        this.currentLane = lane;
    }
}
