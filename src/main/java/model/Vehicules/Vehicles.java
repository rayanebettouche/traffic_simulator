package model.Vehicules;

import java.util.List;

import model.Intersection;
import model.Path;
import model.Road;
import model.Selectable;
import model.Statistics;
import model.TrafficLight;
import utils.Direction;

public abstract class Vehicles implements Selectable {

    // Vehicle dimensions
    protected double width;
    protected double length;

    // Vehicle position
    protected double x;
    protected double y;
    protected Direction currentDirection;

    // Speed characteristics
    protected double accelerationSpeed;
    protected double maxSpeed;
    protected double speed;

    protected double speedSignBoard;
    protected String imagePath;
    protected double consumption;

    // Movement metrics
    protected double distanceTraveled;
    protected double timeStart;

    // Following
    protected boolean followMode;
    protected Vehicles followVehicles;
    protected double safeDistance;

    // Current context
    protected Road currentRoad;
    protected Direction turnDirection;
    protected Path path;

    // AI-based navigation
    protected Intersection targetIntersection;
    protected boolean reachedTarget = false;
    protected List<Intersection> intersectionPool;

    private boolean selected;
    private Statistics statistics;

    // Getters

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getSpeed() {
        return speed;
    }

    public Road getCurrentRoad() {
        return currentRoad;
    }

    public Path getPath() {
        return path;
    }

    public void setPath(Path path) {
        this.path = path;
    }

    @Override
    public void select() {
        selected = true;
    }

    /**
     * Deselects the vehicle
     */
    @Override
    public void deselect() {
        selected = false;
    }

    /**
     * Checks if the vehicle is selected
     * 
     * @return true if the vehicle is selected
     */
    @Override
    public boolean isSelected() {
        return selected;
    }

}
