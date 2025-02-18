package model;

/*
 * Les points for the car to stop
 */

public class Point {
    private int id;// id to konw which stop point is;
    private double x, y;// Coordinates of the stop point
    private Road road; // road for the stop point

    /*
     * Constructs a stop point with ID in the road
     */

    public Point(int id, double x, double y, Road road) {
        if (!isOnRoad(x, y, road)) {
            // throw new IllegalArgumentException("Point (" + x + ", " + y + ") is not on
            // road: " + road.getName());
        }
        this.id = id;
        this.x = x;
        this.y = y;
        this.road = road;
    }

    /*
     * Check the point is on a road
     */

    public boolean isOnRoad(double px, double py, Road road) {
        // get the four point of the intersection
        double x1 = road.getStartIntersection().getX();
        double y1 = road.getStartIntersection().getY();
        double x2 = road.getEndIntersection().getX();
        double y2 = road.getEndIntersection().getY();

        // Check the point is in the square
        boolean withinX = (px >= Math.min(x1, x2)) && (px <= Math.max(x1, x2));
        boolean withinY = (py >= Math.min(y1, y2)) && (py <= Math.max(y1, y2));

        // Check the point is online
        boolean onLine = (px - x1) * (y2 - y1) == (py - y1) * (x2 - x1);

        return withinX && withinY && onLine;
    }

    // some getters
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getId() {
        return id;
    }

    public Road getRoad() {
        return road;
    }

}