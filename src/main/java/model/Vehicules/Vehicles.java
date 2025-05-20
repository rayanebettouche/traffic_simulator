package model.Vehicules;

import model.*;
import model.TrafficLight.Light;
import model.TrafficLight.SignalType;
import utils.Direction;

import java.io.Serializable;
import java.util.*;


/**
 * The {@code Vehicles} class represents a generic vehicle in the traffic simulation
 * It defines the behaviors shared among all types of vehicles
 * 
 * <p>This class is abstract and should be extended by specific vehicle types
 * Each vehicle maintains a reference to the road it is on, its current direction, speed, and visual representation using a {@link JLabel}.
 * 
 * <p>The {@code Vehicles} class also provides logic for movement, intersection handling,
 * traffic light checking, and vehicle replacement if blocked
 */
public abstract class Vehicles implements Selectable, Serializable{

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
	protected double actualConsumption = 0;
	// Movement metrics
	protected double distanceTraveled; // Total distance traveled
	protected double timeStart = 0; // Start time
	// Following parameters
	protected double safeDistance; // Safe distance to maintain
	protected boolean followMode; // Following mode active
	protected Vehicles followVehicles; // Vehicle being followed
	protected int currentPriority = 1; // Vehicle priority level
	protected Road currentRoad; // Current road
	protected Direction turnDirection; // Next turn direction
	protected boolean isWaiting = false; // The vehicle is waiting at the end of the intersection
	// Current context
	protected Lane currentLane;

	protected Path path;
	public int id;
	private boolean isSelected = false;
	private static int idCounter = 0;
	private static int counter = 0;
	private static Random random = new Random();
	public abstract String getType();


	public Vehicles(int x, int y, Lane lane, Road road) {
		this.x = x;
		this.y = y;
		this.currentLane = lane;
		this.currentRoad = road;
		this.currentDirection = lane.getDirection();
		this.speedSignBoard = road.getMaxSpeed();

		id = idCounter;
		idCounter++;
	}

	// AI-based navigation
	protected Intersection targetIntersection;
	protected boolean reachedTarget = false;
	protected List<Intersection> intersectionPool;

	protected double waitingTime = 0; 

	public abstract void accelerate(double speedTarget);

	public void setIntersectionPool(List<Intersection> pool) {
		this.intersectionPool = pool;
	}

	public boolean roll() {
		if (path == null || targetIntersection == null || reachedTarget ||
				path.isEndOfPath(x, y)) {
			chooseNewTargetAndPath();
			return false;
		}

		Road road = path.getActualLane().getRoad();
		if (road == null)
			return false;
		Intersection end = currentLane.getEndIntersection();
		Lane nextLane = path.getNextLane();
		Light light = null;
		if (nextLane != null) {
			light = getLight(currentLane, nextLane);
		}

		double speedTarget = Math.min(speedSignBoard, maxSpeed);
		if (currentLane.getVehicles().size() > 1) {
			List<Vehicles> vehicles = currentLane.getVehicles();

			for (Vehicles vehicle : vehicles) {
				if (vehicle.id == id) {
					continue;
				}
				double distance = distanceToVehicle(vehicle);
				// System.out.println("distance: " + distance + "-- x: " + x + " -- y: " + y +
				// "- type: " + this.getClass());
				if (distance < 0) {
					continue;
				} else if (distance - length < 0) {
					stop();
					return false;
				} else if (distance - speedTarget - length < 0) {
					followVehicles = vehicle;
					followMode = true;
					speedTarget = Math.min(speedTarget, followVehicles.getSpeed());
					break;
				}
			}
		}
		if (followMode && followVehicles.getCurrentRoad() != currentRoad) {
			followMode = false;
			speedTarget = Math.min(speedSignBoard, maxSpeed);
		}
		accelerate(speedTarget);

		if (light != null && light.getCurrentState() == TrafficLight.LightState.RED) {
    		waitingTime += 1; 
    		stop();
    		return false;
		}

		if (distanceToEnd(end) <= speed) {
			// System.out.println("ID: " + id + " " + getClass() + " distanceToEnd: " +
			// distanceToEnd(end) + " idInter: " + end.getX());
			if (!isWaiting) {
				end.addWaitingcar(this);
				isWaiting = true;
			}
			if (light != null && light.getCurrentState() == TrafficLight.LightState.RED) {
				stop();
				return false;
			}

			if (!end.canMove(this)) {
				// printVehicles(end);
				// System.out.println("ID: " + id + " " + getClass() );
				// System.out.println("waiting!");
				stop();
				return false;
			}
			Lane next = path.getNextLane();
			if (next != null && distanceStartLanes(next) < safeDistance) {
				// System.out.println("ID: " + id + " " + getClass() + " distance: " + distanceStartLanes(next));
				// System.out.println(
				// 		"x: " + next.getStartIntersection().getX() + " -- y: " + next.getStartIntersection().getY());
				// System.out.println(
				// 		"x: " + next.getEndIntersection().getX() + " -- y: " + next.getEndIntersection().getY());
				boolean canSwitch = false;
				for (Lane l : next.getRoad().getOtherLanes(next)) {
					if (distanceStartLanes(l) > safeDistance) {
						canSwitch = true;
						break;
					}
				}
				if (!canSwitch) {
					// System.out.println("ID: " + id + " " + getClass() + " switch!: ");
					// printVehicles(next.getEndIntersection());
					stop();
					return false;
				}
			}
		}
		move(speed);
		if (path.isEndOfPath(x, y)) {
			System.out.println("finished: " + counter);
			targetIntersection = null;
			path = null;
			reachedTarget = true;
		}
		return true;
	}

	private Light getLight(Lane actualLane, Lane nextLane) {
		Direction actualDir = actualLane.getDirection();
		Direction nextDir = nextLane.getDirection();
		TrafficLight trafficLight = actualLane.getRoad().getTrafficLightForLane(currentLane);
		List<Light> lights = trafficLight.getLights();
		if (lights.size() < 1) {
			return null;
		}
		if (actualDir == nextDir) {
			for (Light light : lights) {
				if (light.getType() == SignalType.STRAIGHT)
					return light;
			}
		}
		if ((actualDir == Direction.EAST && nextDir == Direction.SOUTH) ||
				(actualDir == Direction.SOUTH && nextDir == Direction.WEST) ||
				(actualDir == Direction.WEST && nextDir == Direction.NORTH) ||
				(actualDir == Direction.NORTH && nextDir == Direction.EAST)) {
			for (Light light : lights) {
				if (light.getType() == SignalType.RIGHT)
					return light;
			}
		}
		if ((actualDir == Direction.EAST && nextDir == Direction.NORTH) ||
				(actualDir == Direction.NORTH && nextDir == Direction.WEST) ||
				(actualDir == Direction.WEST && nextDir == Direction.SOUTH) ||
				(actualDir == Direction.SOUTH && nextDir == Direction.EAST)) {
			for (Light light : lights) {
				if (light.getType() == SignalType.LEFT)
					return light;
			}
		}
		if ((actualDir == Direction.EAST && nextDir == Direction.WEST) ||
				(actualDir == Direction.WEST && nextDir == Direction.EAST) ||
				(actualDir == Direction.NORTH && nextDir == Direction.SOUTH) ||
				(actualDir == Direction.SOUTH && nextDir == Direction.NORTH)) {
			for (Light light : lights) {
				if (light.getType() == SignalType.TURN)
					return light;
			}
		}
		return null;
	}

	protected void move(double speed) {
		if (speed <= 0 || path == null || path.isEndOfPath(x, y))
			return;
		if (currentLane == null)
			return;

		double oldX = x;
		double oldY = y;
		Direction dir = currentLane.getDirection();
		// if (counter == 1) {
		// System.out.println("actualRoad x: " + actualRoad.getEndIntersection().getX()
		// + "-- vehicle x: " + x);
		// System.out.println("actualRoad y: " + actualRoad.getEndIntersection().getY()
		// + "-- vehicle y: " + y);
		// }
		switch (dir) {
			case NORTH:
				y -= speed;
				break;
			case SOUTH:
				y += speed;
				break;
			case EAST:
				x += speed;
				break;
			case WEST:
				x -= speed;
				break;
		}


		if ((currentLane.getDirection() == Direction.EAST && x >= currentLane.getEndIntersection().getX()) ||
				(currentLane.getDirection() == Direction.WEST && x <= currentLane.getEndIntersection().getX()) ||
				(currentLane.getDirection() == Direction.NORTH && y <= currentLane.getEndIntersection().getY()) ||
				(currentLane.getDirection() == Direction.SOUTH && y >= currentLane.getEndIntersection().getY())) {

			Lane nextLane = path.getNextLane();
			if (nextLane != null) {

				counter++;

				if (distanceStartLanes(nextLane) < safeDistance) {
					for (Lane l : nextLane.getRoad().getOtherLanes(nextLane)) {
						if (distanceStartLanes(l) > safeDistance) {
							nextLane = l;
							break;
						}
					}
				}

				changeLane(nextLane);
				path.nextPath();
				path.changeActualLane(nextLane);
				/// System.out.println("index: "+ path.getActualPathIndex() );
			} else {
				x = currentLane.getEndIntersection().getX();
				y = currentLane.getEndIntersection().getY();
				stop();
			}
		}
	}

	public double distanceStartLanes(Lane l) {
		int startY = l.getRoad().getStartIntersection().getY();
		int startX = l.getRoad().getStartIntersection().getX();
		int minDist = Integer.MAX_VALUE;
		for (Vehicles v : l.getVehicles()) {
			int distance = Integer.MAX_VALUE;
			if (v.id == id) {
				continue;
			}
			if (l.getDirection() == Direction.EAST || l.getDirection() == Direction.WEST) {
				distance = (int) Math.abs(startX - (v.getX() - v.getLength()));
			}

			else if (l.getDirection() == Direction.SOUTH || l.getDirection() == Direction.NORTH) {
				distance = (int) Math.abs(startY - (v.getY() - v.getLength()));
			}
			if (minDist > distance) {
				minDist = distance;
			}
		}
		return minDist;
	}

	protected void chooseNewTargetAndPath() {
		if (intersectionPool == null || intersectionPool.isEmpty())
			return;
		int totalWeight = intersectionPool.stream().mapToInt(Intersection::getWeight).sum(); // intersectionPool.size()
																								// ;//
		int rand = random.nextInt(totalWeight);
		int sum = 0;
		for (Intersection i : intersectionPool) {
			sum += i.getWeight();
			if (rand < sum) {
				targetIntersection = i;
				break;
			}
		}
		if (targetIntersection != null) {
			List<Lane> pathToTarget = dijkstra(currentLane.getEndIntersection(), targetIntersection, intersectionPool);
			pathToTarget.add(0, currentLane);
			this.path = new Path(currentLane.getStartIntersection(), targetIntersection, pathToTarget);
			this.reachedTarget = false;
			if (pathToTarget.size() <= 1) {
				path = null;
				// pas de chemin
			}
		}
	}

	public static Path getShortestPath(Intersection start, Intersection end, List<Intersection> intersectionPool) {
		if (end == null && start == null) {
			return null;
		}
		List<Lane> pathToTarget = dijkstra(start, end, intersectionPool);
		Path path = new Path(start, end, pathToTarget);
		return path;
	}

	private void printPath(Path p) {
		int index = 1;
		for (Lane r : p.getPath()) {
			System.out.println("index: " + index + "  -> start: " + r.getStartIntersection().getX() + " "
					+ r.getStartIntersection().getY() + "  ---- end: " + r.getEndIntersection().getX() + " "
					+ r.getEndIntersection().getY());
			index++;
		}
	}

	private void printVehicles(Intersection intersection) {
		System.out.println("INTERSECTION: " + intersection.getId());
		System.out.println("Size: " + intersection.getWaitingcar().size());
		int counter = 1;
		for (Lane lane : intersection.getIncomingLanes()) {
			System.out.println("LANE: " + counter);
			counter++;
			for (Vehicles vehicle : lane.getVehicles()) {
				System.out.println(
						"VEHICLE: " + vehicle.id + " -- x: " + vehicle.getX() + " -- y: " + vehicle.getY());
			}
		}
	}

	public static List<Lane> dijkstra(Intersection start, Intersection end, List<Intersection> intersectionPool) {
		Map<Intersection, Lane> prevRoadMap = new HashMap<>();
		Map<Intersection, Integer> distances = new HashMap<>();
		PriorityQueue<Intersection> queue = new PriorityQueue<>(Comparator.comparingInt(distances::get));

		for (Intersection inter : intersectionPool) {
			distances.put(inter, Integer.MAX_VALUE);
		}
		distances.put(start, 0);
		queue.add(start);

		while (!queue.isEmpty()) {
			Intersection current = queue.poll();
			if (current.equals(end))
				break;

			for (Lane lane : current.getOutgoingLanes()) {
				Intersection neighbor = lane.getEndIntersection();
				int newDist = distances.get(current) + lane.getLength();
				if (newDist < distances.getOrDefault(neighbor, Integer.MAX_VALUE)) {
					distances.put(neighbor, newDist);
					prevRoadMap.put(neighbor, lane);
					queue.add(neighbor);
				}
			}
		}

		List<Lane> path = new ArrayList<>();
		Intersection step = end;
		while (prevRoadMap.containsKey(step)) {
			Lane lane = prevRoadMap.get(step);
			path.add(0, lane);
			step = lane.getStartIntersection();
		}
		return path;
	}

	public void stop() {
		this.speed = 0;
	}

	// Getters
	public double getSafeDistance() {
		return safeDistance;
	}

	public void setSafeDistance(double safeDistance) {
		this.safeDistance = safeDistance;
	}

	public double getX() {
		return x;
	}

	public double getY() {
		return y;
	}

	public void setX(double x) {
		this.x = x;
	}

	public void setY(double y) {
		this.y = y;
	}

	public double getSpeed() {
		return speed;
	}

	public Road getCurrentRoad() {
		return currentRoad;
	}

	public Lane getCurrentLane(){
		return currentLane;
	}

	public Path getPath() {
		return path;
	}


	public void setCurrentLane(Lane currentLane) {
		this.currentLane = currentLane;
	}

	public void setPath(Path path) {
		this.path = path;
	}

	public double getLength() {
		return length;
	}

	public double getWidth() {
		return width;
	}

	public String getImagePath() {
		return imagePath;
	}

	public void setImagePath(String imagePath) {
		this.imagePath = imagePath;
	}

	public void setWidth(double width) {
		this.width = width;
	}

	public void setLength(double length) {
		this.length = length;
	}

	public void changeLane(Lane lane) {
		isWaiting = false;
		currentLane.getEndIntersection().getWaitingcar().remove(this);

		this.currentRoad = lane.getRoad();

		this.currentLane.getVehicles().remove(this);

		this.currentLane = lane;

		this.currentDirection = currentLane.getDirection();
		this.currentLane.getVehicles().add(this);

		// printVehicles(currentLane.getEndIntersection());

		this.speedSignBoard = currentRoad.getMaxSpeed();
		this.resetImagePath();

		this.x = currentLane.getStartIntersection().getX();
		this.y = currentLane.getStartIntersection().getY();
	}

	public double distanceTo(Intersection intersection) {
		return Math.sqrt(Math.pow(intersection.getX() - x, 2) +
				Math.pow(intersection.getY() - y, 2));
	}

	public double distanceToEnd(Intersection intersection) {
		if (currentDirection == Direction.EAST) {
			return intersection.getX() - x;
		} else if (currentDirection == Direction.WEST) {
			return x - intersection.getX();
		} else if (currentDirection == Direction.NORTH) {
			return y - intersection.getY();

		} else {
			return intersection.getY() - y;
		}

	}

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

	public double distanceToStopIntersection() {
		return Math.sqrt(Math.pow(currentLane.getEndIntersection().getX() - x, 2)
				+ Math.pow(currentLane.getEndIntersection().getY() - y, 2));
	}

	/*
	 * For the car go straight
	 */
	public boolean isGoingStraight() {
		return currentDirection == turnDirection;
	}

	public boolean isComingFromRight(Vehicles other) {
		return (this.currentDirection == Direction.NORTH && other.currentDirection == Direction.WEST) ||
				(this.currentDirection == Direction.EAST && other.currentDirection == Direction.NORTH) ||
				(this.currentDirection == Direction.SOUTH && other.currentDirection == Direction.EAST) ||
				(this.currentDirection == Direction.WEST && other.currentDirection == Direction.SOUTH);
	}

	public abstract void resetImagePath();

	public double distanceToVehicle(Vehicles v) {
		if (v == null) {
			return -1;
		}
		if (currentRoad.getId() != v.getCurrentRoad().getId()) {
			return -1;
		}
		switch (currentLane.getDirection()) {
			case EAST:
				return v.getX() - x;
			case WEST:
				return x - v.getX();
			case NORTH:
				return y - v.getY();
			case SOUTH:
				return v.getY() - y;
			default:
				return 0.0;
		}
	}

	public boolean isBlocked(){
		return (path == null && currentLane.getEndIntersection().getOutgoingLanes().size() == 0);
	}

	@Override
	public void deselect() {
		this.isSelected = false;
	}

	@Override
	public boolean isSelected() {
		return isSelected;
	}

	@Override
	public void select() {
		isSelected = true;
	}

	public double getDistanceTraveled() {
		return distanceTraveled;
	}

	public double getMaxSpeed() {
		return maxSpeed;
	}

	public double getAccelerationSpeed() {
		return accelerationSpeed;
	}

	public double getSpeedSignBoard() {
		return speedSignBoard;
	}

	public double getConsumption() {
		return consumption;
	}

	public double getActualConsumption(){
		return actualConsumption;
	}

	public double getTotalWaitingTime(List<Vehicles> vehicles) {
    	double totalWaitingTime = 0;
    	for (Vehicles vehicle : vehicles) {
        	totalWaitingTime += vehicle.waitingTime;
    	}
    	return totalWaitingTime;
	}

	public double getTravelTime() {
    	// Temps actuel en millisecondes
    	double currentTime = System.currentTimeMillis();
    
    	// Temps de trajet (en secondes ou en minutes selon l'unité souhaitée)
    	return (currentTime - timeStart) / 1000.0; // Temps en secondes
	}

}
