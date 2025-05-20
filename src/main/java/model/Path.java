package model;

import java.io.Serializable;
import java.util.List;

/**
 * Represents the path of a vehicle in the traffic simulation.
 */
public class Path implements Serializable{
    private Intersection startIntersection; // Starting intersection
    private Intersection stopIntersection; // Destination intersection
    private List<Lane> path; // List of roads forming the road
    private int actualPathIndex; // Current position in the path

    /**
     * Constructs a new path for a vehicle.
     * 
     * @param startIntersection The starting intersection
     * @param stopIntersection  The destination intersection
     * @param path              The list of roads forming the lanes
     */
    public Path(Intersection startIntersection, Intersection stopIntersection, List<Lane> path) {
        this.startIntersection = startIntersection;
        this.stopIntersection = stopIntersection;
        this.path = path;
        this.actualPathIndex = 0; // Start at the first road
    }

    // Getters
    public Intersection getStartIntersection() {
        return startIntersection;
    }

    public Intersection getStopIntersection() {
        return stopIntersection;
    }

    public List<Lane> getPath() {
        return path;
    }

    public Lane getActualLane() {
        if (actualPathIndex < path.size()) {
            return path.get(actualPathIndex);
        }
        return null;
    }

    public void changeActualLane(Lane lane){
        path.set(actualPathIndex, lane);
    }

    public Lane getNextLane() {
        if (actualPathIndex < path.size() - 1) {
            return path.get(actualPathIndex + 1);
        }
        return null;
    }

    public int getActualPathIndex() {
        return actualPathIndex;
    }

    public void nextPath() {
        if (actualPathIndex < path.size() - 1) {
            actualPathIndex++;
        }
    }

    /**
     * Calculates the distance from a given position to the stop intersection.
     * 
     * @param x Current X coordinate of the vehicle
     * @param y Current Y coordinate of the vehicle
     * @return Distance to the destination
     */
    private double distanceToStopIntersection(double x, double y) {
        return Math.sqrt(Math.pow(stopIntersection.getX() - x, 2) + Math.pow(stopIntersection.getY() - y, 2));
    }

    /**
     * Checks if the vehicle has reached the final destination.
     * 
     * @param x Current X coordinate of the vehicle
     * @param y Current Y coordinate of the vehicle
     * @return True if the vehicle is near its final destination
     */
    public boolean isEndOfPath(double x, double y) {
        return actualPathIndex == path.size() - 1 && distanceToStopIntersection(x, y) <= 5;
    }

    /**
     * Updates the path when a new destination is assigned.
     * 
     * @param newStopIntersection The new destination
     * @param newPath             The new shortest path
     */
    public void updatePath(Intersection newStopIntersection, List<Lane> newPath) {
        this.stopIntersection = newStopIntersection;
        this.path = newPath;
        this.actualPathIndex = 0; // Reset path index
    }
}
