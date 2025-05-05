package model.vehicle;

import model.map.Lane;

import java.util.List;

public class Vehicle {
    private List<Lane> path;
    private int pathIndex = 0;

    private double positionOnLane = 0.0; // current position on the lane
    private double maxSpeed = 15.0;
    private double currentSpeed = 0.0;

    public void setPath(List<Lane> path) {
        this.path = path;
        this.pathIndex = 0;
        this.positionOnLane = 0.0;
    }

    public void update(double deltaTime, double simulationTime) {
        if (path == null || pathIndex >= path.size()) {
            return; // No path or already reached the end of the path
        }

        // simple acceleration model
        currentSpeed = Math.min(currentSpeed + 3.0 * deltaTime, maxSpeed);

        double distanceToMove = currentSpeed * deltaTime;

        while (distanceToMove > 0 && pathIndex < path.size()) {
            Lane currentLane = path.get(pathIndex);
            double laneLength = currentLane.getLength();
            double remaining = laneLength - positionOnLane;

            if (distanceToMove < remaining) {
                positionOnLane += distanceToMove;
                distanceToMove = 0;
            } else {
                // move to the next lane
                distanceToMove -= remaining;
                pathIndex++;
                positionOnLane = 0.0;
            }
        }

        if (pathIndex >= path.size()) {
            System.out.println("Vehicle reached destination.");
        }
    }

    public Lane getCurrentLane() {
        return (pathIndex < path.size()) ? path.get(pathIndex) : null;
    }

    public double getPositionOnLane() {
        return positionOnLane;
    }
}
