package model.map;

public class GridCell {
    private final int x, y;

    private Intersection intersection;
    private RoadSegment roadSegment;
    private Building building;

    public GridCell(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setIntersection(Intersection i) {
        this.intersection = i;
        if (i != null)
            i.setLocation(this);
    }

    public void setRoadSegment(RoadSegment r) {
        this.roadSegment = r;
        if (r != null)
            r.setLocation(this);
    }

    public void setBuilding(Building b) {
        this.building = b;
        if (b != null)
            b.setLocation(this);
    }

    public Intersection getIntersection() {
        return intersection;
    }

    public RoadSegment getRoadSegment() {
        return roadSegment;
    }

    public Building getBuilding() {
        return building;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isEmpty() {
        return intersection == null && roadSegment == null && building == null;
    }
}
