package model.Vehicules;

import model.Point;
import model.Road;
import utils.Direction;

public abstract class Vehicles {
    // Vehicle dimensions
    protected double width;
    protected double length;

    // Vehicle position
    protected double x;
    protected double y;
    protected Direction currentDirection;

    // Speed characteristics
    protected double accelerationSpeed;  // Acceleration rate
    protected double maxSpeed;           // Maximum possible speed
    protected double speed;              // Current speed

    protected double speedSignBoard;     // Speed limit from road sign

    protected String imagePath;          // Path to vehicle image

    protected double consumption;        // Fuel consumption

    // Movement metrics
    protected double distanceTraveled;   // Total distance traveled
    protected double timeStart;          // Start time

    // Following parameters
    protected double safeDistance;       // Safe distance to maintain
    protected boolean followMode;        // Following mode active
    protected Vehicles followVehicles;   // Vehicle being followed

    protected int currentPriority = 1;   // Vehicle priority level

    protected Road currentRoad;          // Current road
    protected Direction turnDirection;    // Next turn direction

    protected Point stopPoint; // point to stop

    /**
     * Activates following mode for a given vehicle
     * @param vehicle The vehicle to follow
     */
    public void setFollowVehicles(Vehicles vehicle) {
        followMode = true;
        followVehicles = vehicle;
    }

    /**
     * Deactivates following mode
     */
    public void desactiveFollowVehicles() {
        followMode = false;
        followVehicles = null;
    }

    public double getSpeed() {
        return speed;
    }

    public abstract void accelerate(double speedTarget);

    /**
     * Moves the vehicle forward considering constraints
     * (speed limit, followed vehicle, etc.)
     * @return true if movement was performed
     */
    public boolean roll() {
        if (followMode) {
            double speedTarget = Math.min(Math.min(speedSignBoard, followVehicles.getSpeed()), maxSpeed);
            accelerate(speedTarget);
            move(speed);
        } else {
            double speedTarget = Math.min(speedSignBoard, maxSpeed);
            accelerate(speedTarget);
            move(speed);
        }
        return true;
    }

    /**
     * Moves the vehicle according to its current direction
     * @param speed Movement speed
     */
    protected void move(double speed) {
        if (speed <= 0 || stopPoint == null)
        return;

        double deltaX = stopPoint.getX() - x;
        double deltaY = stopPoint.getY() - y;
        double distanceToStop = Math.sqrt(deltaX * deltaX + deltaY *deltaY);// calcul the distance between this point and next point

        // if the car arrived
        if (distanceToStop < speed) {
            x = stopPoint.getX();
            y = stopPoint.getY();
            stop(); 
            return;
        }

        double dx = deltaX / distanceToStop;
        double dy = deltaY / distanceToStop;

        // let the car move
        x += dx * speed;
        y += dy * speed;
    }

    public void stop() {
        speed = 0;
    }

    // Getters
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Direction getCurrentDirection() {
        return currentDirection;
    }

    public double getSpeedSignBoard() {
        return speedSignBoard;
    }

    public boolean isFollowMode() {
        return followMode;
    }

    public Vehicles getFollowVehicles() {
        return followVehicles;
    }

    public Road getCurrentRoad() {
        return currentRoad;
    }

    public Direction getTurnDirection() {
        return turnDirection;
    }

    public void setStopPoint(Point stopPoint){
        this.stopPoint = stopPoint;
    }

    public Point getStopPoint(){
        return this.stopPoint;
    }

    /**
     * Changes the current road of the vehicle
     * @param road New road
     */
    public void changeRoad(Road road) {
        currentRoad = road;
        // x = currentRoad.startX;
        // y = currentRoad.startY;
    }

}