package model.Vehicules;

import model.Intersection;
import model.Path;
import model.Road;
import model.Selectable;
import model.Statistics;
import model.TrafficLight;
import utils.Direction;

public abstract class Vehicles implements Selectable {
    // Vehicle dimensions
    protected double width; // width of the vehicle
    protected double length; // length of the vehicle

    // Vehicle position
    protected double x; // x coordinate of the vehicle
    protected double y; // y coordinate of the vehicle
    protected Direction currentDirection; // current direction of the vehicle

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

    protected Path path; // Path of the vehicle

    private boolean selected; // whether the vehicle is selected

	private Statistics statistics;

	public Vehicles(){
		statistics = new Statistics();
	}

    /**
     * Activates following mode for a given vehicle.
     *
     * @param vehicle The vehicle to follow
     */
    public void setFollowVehicles(Vehicles vehicle, Path path) {
        followMode = true;
        followVehicles = vehicle;
        this.path = path;
    }

    /**
     * Deactivates following mode.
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
     * (speed limit, followed vehicle, intersections, etc.).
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
     * Moves the vehicle according to its path while considering intersections
     * and road transitions.
     *
     * @param speed Movement speed
     */
    protected void move(double speed) {
        if (speed <= 0 || path.isEndOfPath(x, y))
            return;

        double distanceToStop, deltaX, deltaY;
        Road actualRoad = path.getActualRoad();

        if (actualRoad == null)
            return; // No road, vehicle should stop

        Intersection nextIntersection = actualRoad.getEndIntersection();

        deltaX = nextIntersection.getX() - x;
        deltaY = nextIntersection.getY() - y;
        distanceToStop = Math.sqrt(deltaX * deltaX + deltaY * deltaY);

        // Check if the vehicle is near an intersection
        if (distanceToStop < speed) {
            x = nextIntersection.getX();
            y = nextIntersection.getY();
			statistics.addTravelDistance(distanceToStop);
            if (!canProceedThroughIntersection(nextIntersection)) {
                stop();
                return;
            }

            // Move to the next road
            Road nextRoad = path.getNextRoad();
            if (nextRoad != null) {
                changeRoad(nextRoad);
                path.nextPath();
            } else {
                stop();
            }
            return;
        }

        int dx = deltaX == 0 ? 0 : deltaX > 0 ? 1 : -1;
        int dy = deltaY == 0 ? 0 : deltaY > 0 ? 1 : -1;

        

        // let the car move
        x += dx * speed;
        y += dy * speed;
		statistics.addTravelDistance(Math.sqrt(dx * speed * dx * speed + dy * speed * dy * speed));
    }

    /**
     * Determines if the vehicle can pass through an intersection.
     * Checks for traffic lights and priority rules.
     *
     * @param intersection The intersection the vehicle is approaching
     * @return True if the vehicle can proceed, false otherwise
     */
    public boolean canProceedThroughIntersection(Intersection intersection) {
        TrafficLight trafficLight = currentRoad.getendTrafficLight();

        if (trafficLight != null && !trafficLight.getLights().isEmpty()) {
            TrafficLight.Light light = trafficLight.getLights().get(0);
            if(light.getCurrentState() == TrafficLight.LightState.RED){
                return false; // Stop at red light
            }
        }

        intersection.addWaitingcar(this);
        return intersection.canMove(this);
    }

    public void stop() {
        speed = 0;
    }

    /**
     * Gets the x coordinate of the vehicle
     * 
     * @return The x coordinate of the vehicle
     */
    public double getX() {
        return x;
    }

    /**
     * Gets the y coordinate of the vehicle
     * 
     * @return The y coordinate of the vehicle
     */
    public double getY() {
        return y;
    }

    /**
     * Gets the current direction of the vehicle
     * 
     * @return The current direction of the vehicle
     */
    public Direction getCurrentDirection() {
        return currentDirection;
    }

    /**
     * Gets the speed sign board of the vehicle
     * 
     * @return The speed sign board of the vehicle
     */
    public double getSpeedSignBoard() {
        return speedSignBoard;
    }

    /**
     * Checks if the vehicle is in follow mode
     * 
     * @return true if the vehicle is in follow mode
     */
    public boolean isFollowMode() {
        return followMode;
    }

    /**
     * Gets the vehicle being followed
     * 
     * @return The vehicle being followed
     */
    public Vehicles getFollowVehicles() {
        return followVehicles;
    }

    /**
     * Gets the current road of the vehicle
     * 
     * @return The current road of the vehicle
     */
    public Road getCurrentRoad() {
        return currentRoad;
    }

    /**
     * Gets the turn direction of the vehicle
     * 
     * @return The turn direction of the vehicle
     */
    public Direction getTurnDirection() {
        return turnDirection;
    }

    /**
     * Gets the path of the vehicle
     * 
     * @return The path of the vehicle
     */
    public Path getPath() {
        return path;
    }

    /**
     * Sets the path of the vehicle
     * 
     * @param path The path of the vehicle
     */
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

    /**
     * Moves to the next path
     */
    public void nextPath() {
        path.nextPath();
    }

    

    

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    /**
     * Determines if the vehicle is turning left.
     */
    public boolean isTurningLeft() {
        return (currentDirection == Direction.NORTH && turnDirection == Direction.WEST) ||
                (currentDirection == Direction.WEST && turnDirection == Direction.SOUTH) ||
                (currentDirection == Direction.SOUTH && turnDirection == Direction.EAST) ||
                (currentDirection == Direction.EAST && turnDirection == Direction.NORTH);
    }

    /**
     * Determines if the vehicle is an ambulance (emergency vehicle).
     */
    public boolean isAmbulanceVehicle() {
        return this instanceof Ambulance;
    }


    /**
     * Changes the current road of the vehicle.
     *
     * @param road New road
     */
    public void changeRoad(Road road) {
        currentRoad = road;
        x = currentRoad.getStartIntersection().getX();
        y = currentRoad.getStartIntersection().getY();
		statistics.updateRoadTrafficJam(road.getName());
        speedSignBoard = currentRoad.getMaxSpeed();  // Met à jour la limite de vitesse selon la route
    }

    public double distanceToStopIntersection() {
        return Math.sqrt(Math.pow(currentRoad.getEndIntersection().getX() - x, 2)
                + Math.pow(currentRoad.getEndIntersection().getY() - y, 2));
    }

    /**
     * Checks if the vehicle is going straight
     * 
     * @return true if the vehicle is going straight
     */
    public boolean isGoingStraight() {
        return turnDirection == currentDirection;
    }

    /**
     * Checks if the vehicle is turning left
     * 
     * @return true if the vehicle is turning left
     */
    public boolean TurnLeft() {
        return (currentDirection == Direction.NORTH && turnDirection == Direction.WEST) ||
                (currentDirection == Direction.WEST && turnDirection == Direction.SOUTH) ||
                (currentDirection == Direction.SOUTH && turnDirection == Direction.EAST) ||
                (currentDirection == Direction.EAST && turnDirection == Direction.NORTH);
    }

    /**
     * Checks if the vehicle is an ambulance
     * 
     * @return true if the vehicle is an ambulance
     */
    public boolean AmbulanceVehicle() {
        return this instanceof Ambulance;
    }

    /**
     * Checks if the vehicle is coming from the right
     * 
     * @param other The vehicle to check
     * @return true if the vehicle is coming from the right
     */
    public boolean isComingFromRight(Vehicles other) {
        return (this.currentDirection == Direction.NORTH && other.currentDirection == Direction.WEST) ||
                (this.currentDirection == Direction.EAST && other.currentDirection == Direction.NORTH) ||
                (this.currentDirection == Direction.SOUTH && other.currentDirection == Direction.EAST) ||
                (this.currentDirection == Direction.WEST && other.currentDirection == Direction.SOUTH);
    }

    /**
     * Selects the vehicle
     */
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

	public Statistics getStatistics(){
		return statistics;
	}

}
