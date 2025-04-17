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
    // Current context
    protected Lane currentLane;
    protected Path path;

    private static int counter = 0;

    public Vehicles(int x, int y, Lane lane, Road road) {
        this.x = x;
        this.y = y;
        this.currentLane = lane;
        this.currentRoad = road;
        this.speedSignBoard = road.getMaxSpeed();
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
        Road road = path.getActualRoad();
        if (road == null)
            return false;
        Intersection end = road.getEndIntersection();
        TrafficLight trafficLight = road.getTrafficLight();
        Light light = null;
        if (trafficLight != null && trafficLight.getLights().size() > 0) {
            light = trafficLight.getLights().get(0);
        }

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
            System.out.println("finished: " + counter);
            targetIntersection = null;
            path = null;
            reachedTarget = true;
        }
        return true;
    }

    /*
     * public boolean roll(){
     * x+= 5;
     * return true;
     * }
     */

    protected void move(double speed) {
        if (speed <= 0 || path == null || path.isEndOfPath(x, y))
            return;
        Road actualRoad = path.getActualRoad();
        if (actualRoad == null || currentLane == null)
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
        Intersection next = actualRoad.getEndIntersection();
        // System.out.println("distanceTo: " + distanceTo(next));

        ///System.out.println("debut x: " + actualRoad.getStartIntersection().getX() + " -- fin x: "
           //     + actualRoad.getEndIntersection().getX() + "-- vehicle x: " + x);
        //System.out.println("debut y: " + actualRoad.getStartIntersection().getY() + "fin y: "
          //      + actualRoad.getEndIntersection().getY() + "-- vehicle y: " + y);
        //System.out.println("Direction: " + actualRoad.getDirection());

        if ((actualRoad.getDirection() == Direction.EAST && x > actualRoad.getEndIntersection().getX()) ||
                (actualRoad.getDirection() == Direction.WEST && x < actualRoad.getEndIntersection().getX()) ||
                (actualRoad.getDirection() == Direction.NORTH && y < actualRoad.getEndIntersection().getY()) ||
                (actualRoad.getDirection() == Direction.SOUTH && y > actualRoad.getEndIntersection().getY())) {
            // System.out.println("Actual ->");
            // System.out.println("debut x: " + actualRoad.getStartIntersection().getX() +"
            // -- fin x: " + actualRoad.getEndIntersection().getX() + "-- vehicle x: " + x);
            // System.out.println("debut y: " + actualRoad.getStartIntersection().getY() +"
            // fin y: " + actualRoad.getEndIntersection().getY() + "-- vehicle y: " + y);
            x = next.getX();
            y = next.getY();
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

    protected void chooseNewTargetAndPath() {
        if (intersectionPool == null || intersectionPool.isEmpty())
            return;
        int totalWeight = intersectionPool.stream().mapToInt(Intersection::getWeight).sum(); // intersectionPool.size()
                                                                                             // ;//
        // System.out.println("totalw: " + totalWeight);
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
            pathToTarget.add(0, currentRoad);
            this.path = new Path(currentRoad.getStartIntersection(), targetIntersection, pathToTarget);
            this.reachedTarget = false;
            if (path != null) {
                //printPath(path);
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

            List<Road> roads = new ArrayList<>();
            roads.addAll(current.getOutgoingRoads());
            roads.addAll(current.getIncomingRoads());
            for (Road road : roads) {
                for (Lane lane : road.getLanes()) {
                    if ((currentDirection == Direction.NORTH && lane.getDirection() != Direction.SOUTH) ||
                            (currentDirection == Direction.WEST && lane.getDirection() != Direction.EAST) ||
                            (currentDirection == Direction.EAST && lane.getDirection() != Direction.WEST) ||
                            (currentDirection == Direction.SOUTH && lane.getDirection() != Direction.NORTH)) {

                    }
                }
            }
            for (Road road : roads) {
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
        this.currentRoad = road;
        this.currentLane.getVehicles().remove(this);
        this.currentLane = road.getLanes().stream()
                .findFirst()
                .orElse(null);
        if (this.currentLane != null) {
            this.currentDirection = currentLane.getDirection();
            this.currentLane.getVehicles().add(this);
        }
        this.speedSignBoard = road.getMaxSpeed();

        this.resetImagePath();
        this.x = road.getStartIntersection().getX();
        this.y = road.getStartIntersection().getY();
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

}
