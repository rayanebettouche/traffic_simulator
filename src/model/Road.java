package model;

public class Road {
    private int id;
    private String name;
    private Intersection startIntersection;
    private Intersection endIntersection;
    private int length;
    private int maxSpeed;
    private int numLanes;
    private boolean hasTrafficLight;

    public Road(int id, String name, Intersection startIntersection, Intersection endIntersection, int length,
            int maxSpeed, int numLanes, boolean hasTrafficLight) {
        this.id = id;
        this.name = name;
        this.startIntersection = startIntersection;
        this.endIntersection = endIntersection;
        this.length = length;
        this.maxSpeed = maxSpeed;
        this.numLanes = numLanes;
        this.hasTrafficLight = hasTrafficLight;

        startIntersection.addOutgoingRoad(this);
        endIntersection.addIncomingRoad(this);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Intersection getStartIntersection() {
        return startIntersection;
    }

    public Intersection getEndIntersection() {
        return endIntersection;
    }

    public int getLength() {
        return length;
    }

    public int getMaxSpeed() {
        return maxSpeed;
    }

    public int getNumLanes() {
        return numLanes;
    }

    public boolean hasTrafficLight() {
        return hasTrafficLight;
    }

    public void setHasTrafficLight(boolean hasTrafficLight) {
        this.hasTrafficLight = hasTrafficLight;
    }
}