package model.Vehicules;

import model.Road;

public class RoadSide {
    public static int width = 10;
    private int length;

    private Road adjacentRoad;

    public RoadSide(Road road) {
        this.adjacentRoad = road;
        this.length = road.getLength();
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public Road getAdjacentRoad() {
        return adjacentRoad;
    }

}
