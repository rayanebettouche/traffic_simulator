package model.Vehicules;

import model.*;
import model.TrafficLight.Light;
import utils.Direction;

import java.io.Serializable;
import java.util.*;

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
	protected double timeStart; // Start time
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

	public Vehicles(int x, int y, Lane lane, Road road) {
		this.x = x;
		this.y = y;
		this.currentLane = lane;
		this.currentRoad = road;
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

		Road road = path.getActualRoad();
		if (road == null)
			return false;
		Intersection end = road.getEndIntersection();
		TrafficLight trafficLight = road.getTrafficLightForLane(currentLane);
		Light light = trafficLight.getLights().get(0);

		double speedTarget = Math.min(speedSignBoard, maxSpeed);
		if (followMode) {
			speedTarget = Math.min(speedTarget, followVehicles.getSpeed());
		}
		if (currentLane.getVehicles().size() > 1) {
			List<Vehicles> vehicles = currentLane.getVehicles();

			for (Vehicles vehicle : vehicles) {
				if (vehicle.id == id) {
					continue;
				}
				double distance = distanceToVehicle(vehicle);
				System.out
						.println("distance: " + distance + "-- x: " + x + " -- y: " + y + "  type: " + this.getClass());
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
		if (trafficLight != null && trafficLight.getLights().size() > 0) {
			light = trafficLight.getLights().get(0);
		}

		if (light != null && light.getCurrentState() == TrafficLight.LightState.RED) {
    		waitingTime += 1; 
    		stop();
    		return false;
		}

		if (distanceToEnd(end) <= speed) {
			if (!isWaiting) {
				end.addWaitingcar(this);
				isWaiting = true;
			}
			if (light != null && light.getCurrentState() == TrafficLight.LightState.RED) {
				stop();
				return false;
			}
			if (!end.canMove(this)) {
				printVehicles(end);
				stop();
				return false;
			}
			Road next = path.getNextRoad();
			if (next != null) {
				boolean canSwitch = false;
				for (Lane l : next.getLanes()) {
					if (distanceIntersectionVehicle(l) > safeDistance) {
						canSwitch = true;
						break;
					}
				}
				if (!canSwitch) {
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

	protected void move(double speed) {
		if (speed <= 0 || path == null || path.isEndOfPath(x, y))
			return;
		Road actualRoad = path.getActualRoad();
		if (actualRoad == null || currentLane == null)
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

		actualConsumption += consumption * speed / maxSpeed;

		double dx = x - oldX;
    	double dy = y - oldY;
    	double distance = Math.sqrt(dx * dx + dy * dy);
    
   		distanceTraveled += distance;
		Intersection next = actualRoad.getEndIntersection();
		// System.out.println("distanceTo: " + distanceTo(next));

		/// System.out.println("debut x: " + actualRoad.getStartIntersection().getX() +
		/// " -- fin x: "
		// + actualRoad.getEndIntersection().getX() + "-- vehicle x: " + x);
		// System.out.println("debut y: " + actualRoad.getStartIntersection().getY() +
		/// "fin y: "
		// + actualRoad.getEndIntersection().getY() + "-- vehicle y: " + y);
		// System.out.println("Direction: " + actualRoad.getDirection());

		if ((actualRoad.getDirection() == Direction.EAST && x >= actualRoad.getEndIntersection().getX()) ||
				(actualRoad.getDirection() == Direction.WEST && x <= actualRoad.getEndIntersection().getX()) ||
				(actualRoad.getDirection() == Direction.NORTH && y <= actualRoad.getEndIntersection().getY()) ||
				(actualRoad.getDirection() == Direction.SOUTH && y >= actualRoad.getEndIntersection().getY())) {
			// System.out.println("Actual ->");
			// System.out.println("debut x: " + actualRoad.getStartIntersection().getX() +"
			// -- fin x: " + actualRoad.getEndIntersection().getX() + "-- vehicle x: " + x);
			// System.out.println("debut y: " + actualRoad.getStartIntersection().getY() +"
			// fin y: " + actualRoad.getEndIntersection().getY() + "-- vehicle y: " + y);
			// x = next.getX();
			// y = next.getY();
			Road nextRoad = path.getNextRoad();
			if (nextRoad != null) {
				// System.out.println("Next ->");
				// System.out.println("debut x: " + nextRoad.getStartIntersection().getX() +" --
				// fin x: " + nextRoad.getEndIntersection().getX() + "-- vehicle x: " + x);
				// System.out.println("debut y: " + nextRoad.getStartIntersection().getY() +"
				// fin y: " + nextRoad.getEndIntersection().getY() + "-- vehicle y: " + y);
				// System.out.println("changeRoad -> " + counter);
				counter++;
				changeRoad(nextRoad);
				path.nextPath();
				/// System.out.println("index: "+ path.getActualPathIndex() );
			} else {
				stop();
			}
		}
	}

	private Lane getNextLane(Road next) {
		int startY = next.getStartIntersection().getY();
		int startX = next.getStartIntersection().getX();
		int minDist = Integer.MAX_VALUE;
		Lane minLane = next.getLanes().get(0);

		for (Lane l : next.getLanes()) {
			for (Vehicles v : l.getVehicles()) {
				int distance = Integer.MAX_VALUE;
				if (v.id == id) {
					continue;
				}
				if (next.getDirection() == Direction.EAST || next.getDirection() == Direction.WEST) {
					distance = (int) Math.abs(startX - v.getX());
				} else if (next.getDirection() == Direction.NORTH || next.getDirection() == Direction.SOUTH) {
					distance = (int) Math.abs(v.getY() - startY);
				}
				if (minDist > distance) {
					minDist = distance;
					minLane = l;
				}
			}
		}
		return minLane;
	}

	private double distanceIntersectionVehicle(Lane l) {
		int startY = l.getRoad().getStartIntersection().getY();
		int startX = l.getRoad().getStartIntersection().getX();
		int minDist = Integer.MAX_VALUE;
		for (Vehicles v : l.getVehicles()) {
			int distance = Integer.MAX_VALUE;
			if (v.id == id) {
				continue;
			}
			if (l.getDirection() == Direction.EAST || l.getDirection() == Direction.WEST) {
				distance = (int) Math.abs(startX - v.getX());
			} else if (l.getDirection() == Direction.NORTH || l.getDirection() == Direction.SOUTH) {
				distance = (int) Math.abs(v.getY() - startY);
			}
			if (minDist > distance) {
				minDist = distance;
			}
		}
		// System.out.println(minDist);
		return minDist;
	}

	protected void chooseNewTargetAndPath() {
		if (intersectionPool == null || intersectionPool.isEmpty())
			return;
		int totalWeight = intersectionPool.stream().mapToInt(Intersection::getWeight).sum(); // intersectionPool.size()
																								// ;//
		// System.out.println("totalw: " + totalWeight);
		int rand = random.nextInt(totalWeight);
		// System.out.println("random: " + rand);
		int sum = 0;
		for (Intersection i : intersectionPool) {
			sum += i.getWeight();
			if (rand < sum) {
				targetIntersection = i;
				break;
			}
		}

		if (targetIntersection != null) {
			List<Road> pathToTarget = dijkstra(currentRoad.getEndIntersection(), targetIntersection);
			pathToTarget.add(0, currentRoad);
			this.path = new Path(currentRoad.getStartIntersection(), targetIntersection, pathToTarget);
			this.reachedTarget = false;

			if (path != null) {
				// System.out.println("x: " + x + " -- y: " + y);
				// printPath(path);
			}

			if (pathToTarget.size() <= 1) {
				path = null;
			}
		}
	}

	private void printPath(Path p) {
		int index = 1;
		for (Road r : p.getPath()) {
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
		for (Road road : intersection.getIncomingRoads()) {
			System.out.println("ROAD: " + road.getId() + " -> Start x: " + road.getStartIntersection().getX() + " y: "
					+ road.getStartIntersection().getY() + "  End x: " + road.getEndIntersection().getX() + " y: "
					+ road.getEndIntersection().getY());
			for (Lane l : road.getLanes()) {
				System.out.println("LANE: " + counter);
				counter++;
				for (Vehicles vehicle : l.getVehicles()) {
					System.out.println(
							"VEHICLE: " + vehicle.id + " -- x: " + vehicle.getX() + " -- y: " + vehicle.getY());
				}
			}
		}
	}

	private List<Road> dijkstra(Intersection start, Intersection end) {
		Map<Intersection, Road> prevRoadMap = new HashMap<>();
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

			for (Road road : current.getOutgoingRoads()) {
				Intersection neighbor = road.getEndIntersection();
				int newDist = distances.get(current) + road.getLength();
				if (newDist < distances.getOrDefault(neighbor, Integer.MAX_VALUE)) {
					distances.put(neighbor, newDist);
					prevRoadMap.put(neighbor, road);
					queue.add(neighbor);
				}
			}
		}

		List<Road> path = new ArrayList<>();
		Intersection step = end;
		while (prevRoadMap.containsKey(step)) {
			Road road = prevRoadMap.get(step);
			path.add(0, road);
			step = road.getStartIntersection();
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

	public Path getPath() {
		return path;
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

	public void changeRoad(Road road) {
		isWaiting = false;
		currentRoad.getEndIntersection().getWaitingcar().remove(this);
		this.currentRoad = road;
		this.currentLane.getVehicles().remove(this);

		// find the best lane
		int numLane = currentLane.getId();
		/*
		 * int minSize = road.getLanes().stream()
		 * .mapToInt(lane -> lane.getVehicles().size())
		 * .min()
		 * .orElse(Integer.MAX_VALUE);
		 * 
		 * this.currentLane = road.getLanes().stream()
		 * .filter(lane -> lane.getVehicles().size() == minSize)
		 * .sorted(Comparator.comparingInt(lane -> lane.getId() == numLane ? 0 : 1))
		 * .findFirst()
		 * .orElse(null);
		 */

		List<Lane> lanes = road.getLanes();

		// Choix de la lane en fonction de la distance, de l'ID et du nombre de
		// véhicules
		this.currentLane = lanes.stream()
				.filter(l -> distanceIntersectionVehicle(l) > safeDistance)
				.sorted((l1, l2) -> {
					double d1 = distanceIntersectionVehicle(l1);
					double d2 = distanceIntersectionVehicle(l2);
					if (d1 != d2) {
						// Priorité à la plus grande distance
						return Double.compare(d2, d1);
					}
					// Egalité de distance : on favorise l'ID identique à la lane courante
					int p1 = (l1.getId() == numLane) ? 0 : 1;
					int p2 = (l2.getId() == numLane) ? 0 : 1;
					if (p1 != p2) {
						return Integer.compare(p1, p2);
					}
					// Enfin, on choisit la lane avec le moins de véhicules
					return Integer.compare(l1.getVehicles().size(), l2.getVehicles().size());
				})
				.findFirst()
				.orElse(null); // Toujours présente suite à la vérification préalable

		/*
		 * this.currentLane = road.getLanes().stream()
		 * .findFirst()
		 * .orElse(null);
		 */

		if (this.currentLane != null) {
			this.currentDirection = currentLane.getDirection();
			this.currentLane.getVehicles().add(this);
		}
		printVehicles(road.getEndIntersection());

		this.speedSignBoard = road.getMaxSpeed();

		this.resetImagePath();

		this.x = road.getStartIntersection().getX();
		this.y = road.getStartIntersection().getY();
	}

	public double distanceTo(Intersection intersection) {
		return Math.sqrt(Math.pow(intersection.getX() - x, 2) +
				Math.pow(intersection.getY() - y, 2));
	}

	public double distanceToEnd(Intersection intersection) {
		if (currentDirection == Direction.EAST || currentDirection == Direction.WEST) {
			return Math.abs(x - intersection.getX());
		} else {
			return Math.abs(y - intersection.getY());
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
		return Math.sqrt(Math.pow(currentRoad.getEndIntersection().getX() - x, 2)
				+ Math.pow(currentRoad.getEndIntersection().getY() - y, 2));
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
		if (currentRoad != v.getCurrentRoad()) {
			return -1;
		}
		switch (currentRoad.getDirection()) {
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
