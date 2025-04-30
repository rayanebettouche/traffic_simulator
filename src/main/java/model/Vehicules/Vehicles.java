package model.Vehicules;

import model.*;
import model.TrafficLight.Light;
import utils.Direction;

import java.util.*;

public abstract class Vehicles implements Selectable {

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
                //System.out.println("distance: " + distance + "-- x: " + x + " -- y: " + y + "  type: " + this.getClass());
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
            Lane next = path.getNextLane();
            if (next != null) {
                if (distanceStartLanes(next) < safeDistance){
                    stop();
                    return false;
                }
                boolean canSwitch = false;
                for (Lane l : next.getRoad().getOtherLanes(next)) {
                    if (distanceStartLanes(l) > safeDistance) {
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
        Lane actualLane = path.getActualLane();
        if (actualLane == null || currentLane == null)
            return;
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
        Intersection next = actualLane.getEndIntersection();
        // System.out.println("distanceTo: " + distanceTo(next));

        /// System.out.println("debut x: " + actualRoad.getStartIntersection().getX() +
        /// " -- fin x: "
        // + actualRoad.getEndIntersection().getX() + "-- vehicle x: " + x);
        // System.out.println("debut y: " + actualRoad.getStartIntersection().getY() +
        /// "fin y: "
        // + actualRoad.getEndIntersection().getY() + "-- vehicle y: " + y);
        // System.out.println("Direction: " + actualRoad.getDirection());

        if ((actualLane.getDirection() == Direction.EAST && x >= actualLane.getEndIntersection().getX()) ||
                (actualLane.getDirection() == Direction.WEST && x <= actualLane.getEndIntersection().getX()) ||
                (actualLane.getDirection() == Direction.NORTH && y <= actualLane.getEndIntersection().getY()) ||
                (actualLane.getDirection() == Direction.SOUTH && y >= actualLane.getEndIntersection().getY())) {
            // System.out.println("Actual ->");
            // System.out.println("debut x: " + actualRoad.getStartIntersection().getX() +"
            // -- fin x: " + actualRoad.getEndIntersection().getX() + "-- vehicle x: " + x);
            // System.out.println("debut y: " + actualRoad.getStartIntersection().getY() +"
            // fin y: " + actualRoad.getEndIntersection().getY() + "-- vehicle y: " + y);
            // x = next.getX();
            // y = next.getY();
            Lane nextLane = path.getNextLane();
            if (nextLane != null) {
                // System.out.println("Next ->");
                // System.out.println("debut x: " + nextRoad.getStartIntersection().getX() +" --
                // fin x: " + nextRoad.getEndIntersection().getX() + "-- vehicle x: " + x);
                // System.out.println("debut y: " + nextRoad.getStartIntersection().getY() +"
                // fin y: " + nextRoad.getEndIntersection().getY() + "-- vehicle y: " + y);
                // System.out.println("changeRoad -> " + counter);
                counter++;
                changeLane(nextLane);
                path.nextPath();
                path.changeActualLane(currentLane);
                /// System.out.println("index: "+ path.getActualPathIndex() );
            } else {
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
                distance = (int) Math.abs(startX - v.getX());
            } else if (l.getDirection() == Direction.NORTH || l.getDirection() == Direction.SOUTH) {
                distance = (int) Math.abs(v.getY() - startY);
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
            List<Lane> pathToTarget = dijkstra(currentRoad.getEndIntersection(), targetIntersection, intersectionPool);
            pathToTarget.add(0, currentLane);
            this.path = new Path(currentRoad.getStartIntersection(), targetIntersection, pathToTarget);
            this.reachedTarget = false;
            if (pathToTarget.size() <= 1) {
                path = null;
                // pas de chemin
            }
        }
    }

    protected static Path getShortestPath(Intersection start, Intersection end, List<Intersection> intersectionPool) {
        if (end == null && start == null){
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

    public void changeLane(Lane lane) {
        isWaiting = false;
        currentRoad.getEndIntersection().getWaitingcar().remove(this);
        this.currentRoad = lane.getRoad();

        this.currentLane.getVehicles().remove(this);

        if (distanceStartLanes(lane) > safeDistance){
            currentLane = lane;
        }
        else{
            for (Lane l : lane.getRoad().getOtherLanes(lane)) {
                if (distanceStartLanes(l) > safeDistance) {
                    currentLane = lane;
                    break;
                }
            }
        }

        if (this.currentLane != null) {
            this.currentDirection = currentLane.getDirection();
            this.currentLane.getVehicles().add(this);
        }
        printVehicles(currentRoad.getEndIntersection());

        this.speedSignBoard = currentRoad.getMaxSpeed();

        this.resetImagePath();

        this.x = currentRoad.getStartIntersection().getX();
        this.y = currentRoad.getStartIntersection().getY();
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

}
