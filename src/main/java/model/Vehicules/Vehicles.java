package model.Vehicules;

import model.Intersection;
import model.Path;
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
    protected double accelerationSpeed; // Acceleration rate
    protected double maxSpeed; // Maximum possible speed
    protected double speed; // Current speed

    protected double speedSignBoard; // Speed limit from road sign

    protected String imagePath; // Path to vehicle image

    protected double consumption; // Fuel consumption

    // Movement metrics
    protected double distanceTraveled; // Total distance traveled
    protected double timeStart; // Start time

    // Following parameters
    protected double safeDistance; // Safe distance to maintain
    protected boolean followMode; // Following mode active
    protected Vehicles followVehicles; // Vehicle being followed

    protected int currentPriority = 1; // Vehicle priority level

    protected Road currentRoad; // Current road
    protected Direction turnDirection; // Next turn direction

    protected Path path;

    /**
     * Activates following mode for a given vehicle
     * 
     * @param vehicle The vehicle to follow
     */
    public void setFollowVehicles(Vehicles vehicle, Path path) {
        followMode = true;
        followVehicles = vehicle;
        this.path = path;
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
     * 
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
     * 
     * @param speed Movement speed
     */
    protected void move(double speed) {
        if (speed <= 0 || path.isEndOfPath(x, y))
            return;

        double distanceToStop, deltaX, deltaY;
        if (path.getActualRoad() == path.getStopPoint().getRoad()) {
            deltaX = path.getStopPoint().getX() - x;
            deltaY = path.getStopPoint().getY() - y;
            distanceToStop = Math.sqrt(deltaX * deltaX + deltaY * deltaY);

            // if the car arrived
            if (distanceToStop < speed) {
                x = path.getStopPoint().getX();
                y = path.getStopPoint().getY();
                stop();
                return;
            }
        } else {
            deltaX = path.getActualRoad().getStartIntersection().getX() - x;
            deltaY = path.getActualRoad().getStartIntersection().getY() - y;
            distanceToStop = Math.sqrt(deltaX * deltaX + deltaY * deltaY);// calcul the distance between this point and
                                                                          // next point

            // if the car arrived at the end of the road and more speed than the distance to
            // the next point
            if (distanceToStop < speed) {
                x = path.getStopPoint().getX();
                y = path.getStopPoint().getY();
                changeRoad(path.getNextRoad());
                path.nextPath();
                speed = speed - distanceToStop;
                return;
            }
        }

        int dx = deltaX == 0 ? 0 : deltaX > 0 ? 1 : -1;
        int dy = deltaY == 0 ? 0 : deltaY > 0 ? 1 : -1;

        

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

    public Path getPath() {
        return path;
    }

    public void setPath(Path path) {
        this.path = path;
    }

    public double getLength() {
        return length;
    }

    public void setLength(double length) {
        this.length = length;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public boolean isEndOfPath() {
        return path.isEndOfPath(x, y);
    }

    public void nextPath() {
        path.nextPath();
    }

    private double distanceToEndRoad() {
        return Math.sqrt(Math.pow(currentRoad.getEndIntersection().getX() - x, 2)
                + Math.pow(currentRoad.getEndIntersection().getY() - y, 2));
    }

    public double distanceTo(Vehicles vehicle) {
        return Math.sqrt(Math.pow(vehicle.getX() - x, 2) + Math.pow(vehicle.getY() - y, 2));
    }

    public boolean isEndOfRoad() {
        return distanceToEndRoad() <= length;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    /**
     * Changes the current road of the vehicle
     * 
     * @param road New road
     */
    public void changeRoad(Road road) {
        currentRoad = road;
        x = currentRoad.getStartIntersection().getX();
        y = currentRoad.getStartIntersection().getY();
        speedSignBoard = currentRoad.getMaxSpeed();  // Met à jour la limite de vitesse selon la route
    }

    public double distanceToStopIntersection() {
        return Math.sqrt(Math.pow(currentRoad.getEndIntersection().getX() - x, 2)
                + Math.pow(currentRoad.getEndIntersection().getY() - y, 2));
    }

    /*
<<<<<<< HEAD
     * For the car go straight
=======
     * Check if the vehicle is going straight
>>>>>>> 3255e4e637935e237f25ce3a46e1d7eafb8fa50d
     */
    public boolean isGoingStraight() {
        return turnDirection == currentDirection;
    }

    /*
     * Check if the vehicle is turning left
     */
    public boolean TurnLeft() {
        return (currentDirection == Direction.NORTH && turnDirection == Direction.WEST) ||
                (currentDirection == Direction.WEST && turnDirection == Direction.SOUTH) ||
                (currentDirection == Direction.SOUTH && turnDirection == Direction.EAST) ||
                (currentDirection == Direction.EAST && turnDirection == Direction.NORTH);
    }

    /*
     * Check if the vehicle has priority (ambulance)
     */
    public boolean AmbulanceVehicle() {
        return this instanceof Ambulance;
    }

    /*
     * Check if there is another vehicle coming from the right
     */
    public boolean isComingFromRight(Vehicles other) {
        return (this.currentDirection == Direction.NORTH && other.currentDirection == Direction.WEST) ||
                (this.currentDirection == Direction.EAST && other.currentDirection == Direction.NORTH) ||
                (this.currentDirection == Direction.SOUTH && other.currentDirection == Direction.EAST) ||
                (this.currentDirection == Direction.WEST && other.currentDirection == Direction.SOUTH);
    }

}