package model.Vehicules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;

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

    public void setIntersectionPool(List<Intersection> pool) {
        this.intersectionPool = pool;
    }

    public boolean roll() {
        if (path == null || targetIntersection == null || reachedTarget || path.isEndOfPath(x, y)) {
            chooseNewTargetAndPath();
            return false;
        }

        Road road = path.getActualRoad();
        if (road == null)
            return false;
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

        double speedTarget = Math.min(speedSignBoard, maxSpeed);
        accelerate(speedTarget);
        move(speed);

        if (path.isEndOfPath(x, y)) {
            reachedTarget = true;
            targetIntersection = null;
        }
        return true;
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

    public abstract void accelerate(double speedTarget);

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

    // Setter
    public void setPath(Path path) {
        this.path = path;
    }

    protected void move(double speed) {
        if (speed <= 0 || path == null || path.isEndOfPath(x, y))
            return;

        Road actualRoad = path.getActualRoad();
        if (actualRoad == null)
            return;
        Intersection next = actualRoad.getEndIntersection();

        double dx = next.getX() - x;
        double dy = next.getY() - y;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < speed) {
            x = next.getX();
            y = next.getY();
            Road nextRoad = path.getNextRoad();
            if (nextRoad != null) {
                changeRoad(nextRoad);
                path.nextPath();
            } else {
                stop();
            }
            return;
        }

        int dirX = dx == 0 ? 0 : dx > 0 ? 1 : -1;
        int dirY = dy == 0 ? 0 : dy > 0 ? 1 : -1;
        x += dirX * speed;
        y += dirY * speed;
    }

    public void stop() {
        this.speed = 0;
    }

    public void changeRoad(Road road) {
        currentRoad = road;
        x = road.getStartIntersection().getX();
        y = road.getStartIntersection().getY();
    }

    public double distanceTo(Intersection intersection) {
        return Math.sqrt(Math.pow(intersection.getX() - x, 2) + Math.pow(intersection.getY() - y, 2));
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
