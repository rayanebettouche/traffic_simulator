package model.Vehicules;

import model.*;
import utils.Direction;

import java.util.*;
import java.util.stream.Collectors;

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
    protected Lane currentLane;
    protected Direction turnDirection;
    protected Path path;

    // AI-based navigation
    protected Intersection targetIntersection;
    protected boolean reachedTarget = false;
    protected List<Intersection> intersectionPool;

    public abstract void accelerate(double speedTarget);

    public void setIntersectionPool(List<Intersection> pool) {
        this.intersectionPool = pool;
    }

    public boolean roll() {
        // 1. Check if a new target or path needs to be selected
        if (path == null || targetIntersection == null || reachedTarget || path.isEndOfPath(x, y)) {
            chooseNewTargetAndPath();
            return false;
        }

        Road road = path.getActualRoad();
        if (road == null || currentLane == null)
            return false;

        // 2. Sort vehicles in the lane based on direction (to identify front vehicles)
        Comparator<Vehicles> comparator = (v1, v2) -> {
            switch (currentLane.getDirection()) {
                case NORTH:
                    return Double.compare(v1.getY(), v2.getY());
                case SOUTH:
                    return Double.compare(v2.getY(), v1.getY());
                case EAST:
                    return Double.compare(v2.getX(), v1.getX());
                case WEST:
                    return Double.compare(v1.getX(), v2.getX());
                default:
                    return 0;
            }
        };
        currentLane.getVehicles().sort(comparator);

        // 3. Check front vehicle and keep safe distance
        int index = currentLane.getVehicles().indexOf(this);
        if (index > 0) {
            Vehicles frontCar = currentLane.getVehicles().get(index - 1);
            double gap = this.distanceTo(frontCar);

            if (gap < safeDistance) {
                // 4. Attempt lane change if too close to front vehicle
                List<Lane> candidates = currentRoad.getLanes().stream()
                        .filter(l -> l.getDirection() == currentDirection && l != currentLane)
                        .collect(Collectors.toList());

                for (Lane altLane : candidates) {
                    boolean safe = altLane.getVehicles().stream()
                            .noneMatch(v -> this.distanceTo(v) < safeDistance);

                    if (safe) {
                        currentLane.getVehicles().remove(this);
                        currentLane = altLane;
                        currentLane.getVehicles().add(this);
                        System.out.println("Vehicle " + this + " changed lane to " + altLane);
                        break;
                    }
                }

                // 5. If lane change not possible, stop to avoid collision
                if (currentLane.getVehicles().indexOf(this) > 0 &&
                        this.distanceTo(currentLane.getVehicles()
                                .get(currentLane.getVehicles().indexOf(this) - 1)) < safeDistance) {
                    stop();
                    return false;
                }
            }
        }

        // 6. Handle traffic light and intersection priority
        Intersection end = road.getEndIntersection();
        TrafficLight light = road.getTrafficLight();

        if (distanceTo(end) <= 5) {
            end.addWaitingcar(this);
            if (light != null && light.getCurrentState() == TrafficLight.LightState.RED) {
                stop();
                return false;
            }
            if (!end.canMove(this)) {
                stop();
                return false;
            }
        }

        // 7. Proceed with motion
        double speedTarget = Math.min(speedSignBoard, maxSpeed);
        accelerate(speedTarget);
        move(speed);

        // 8. If arrived at destination, reset target
        if (path.isEndOfPath(x, y)) {
            reachedTarget = true;
            targetIntersection = null;
        }

        return true;
    }

    protected void move(double speed) {
        if (speed <= 0 || path == null || path.isEndOfPath(x, y))
            return;

        Road actualRoad = path.getActualRoad();
        if (actualRoad == null || currentLane == null)
            return;

        Direction dir = currentLane.getDirection();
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

        Intersection next = actualRoad.getEndIntersection();
        if (distanceTo(next) <= speed) {
            x = next.getX();
            y = next.getY();
            Road nextRoad = path.getNextRoad();
            if (nextRoad != null) {
                changeRoad(nextRoad);
                path.nextPath();
            } else {
                stop();
            }
        }
    }

    protected void chooseNewTargetAndPath() {
        if (intersectionPool == null || intersectionPool.isEmpty())
            return;

        int totalWeight = intersectionPool.stream().mapToInt(Intersection::getWeight).sum();
        int rand = new Random().nextInt(totalWeight);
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
            this.path = new Path(currentRoad.getEndIntersection(), targetIntersection, pathToTarget);
            this.reachedTarget = false;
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

    public void changeRoad(Road road) {
        this.currentRoad = road;
        this.currentLane = road.getLanes().stream()
                .filter(lane -> lane.getDirection() == this.currentDirection)
                .findFirst()
                .orElse(null);

        if (this.currentLane != null) {
            this.currentLane.getVehicles().add(this);
        }

        this.x = road.getStartIntersection().getX();
        this.y = road.getStartIntersection().getY();
    }

    public double distanceTo(Intersection intersection) {
        return Math.sqrt(Math.pow(intersection.getX() - x, 2) + Math.pow(intersection.getY() - y, 2));
    }

    public double distanceTo(Vehicles otVehicles) {
        return Math.sqrt(Math.pow(otVehicles.getX() - x, 2) + Math.pow(otVehicles.getY() - y, 2));
    }

    public boolean isTurningLeft() {
        return (currentDirection == Direction.NORTH && turnDirection == Direction.WEST) ||
                (currentDirection == Direction.WEST && turnDirection == Direction.SOUTH) ||
                (currentDirection == Direction.SOUTH && turnDirection == Direction.EAST) ||
                (currentDirection == Direction.EAST && turnDirection == Direction.NORTH);
    }

    public boolean isGoingStraight() {
        return currentDirection == turnDirection;
    }

    public boolean isComingFromRight(Vehicles other) {
        return (this.currentDirection == Direction.NORTH && other.currentDirection == Direction.WEST) ||
                (this.currentDirection == Direction.EAST && other.currentDirection == Direction.NORTH) ||
                (this.currentDirection == Direction.SOUTH && other.currentDirection == Direction.EAST) ||
                (this.currentDirection == Direction.WEST && other.currentDirection == Direction.SOUTH);
    }

    public boolean isAmbulanceVehicle() {
        return this instanceof Ambulance;
    }
}
