package model.map;

import java.util.*;

public class CityMap {
    private final int width, height;
    private final GridCell[][] grid;

    private final List<Intersection> intersections = new ArrayList<>();
    private final List<Road> roads = new ArrayList<>();
    private final List<Lane> lanes = new ArrayList<>();

    public CityMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new GridCell[width][height];

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                grid[i][j] = new GridCell(i, j);
            }
        }
    }

    // Grid Access
    public GridCell getCell(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height)
            return null;
        return grid[x][y];
    }

    // Place Element
    public void placeIntersection(int x, int y, Intersection i) {
        GridCell cell = getCell(x, y);
        if (cell != null && cell.getIntersection() == null) {
            cell.setIntersection(i);
            addIntersection(i);
        }
    }

    public void placeRoadSegment(int x, int y, RoadSegment r) {
        GridCell cell = getCell(x, y);
        if (cell != null) {
            cell.setRoadSegment(r);
            r.setLocation(cell);
        }
    }

    public void placeBuilding(int x, int y, Building b) {
        GridCell cell = getCell(x, y);
        if (cell != null) {
            cell.setBuilding(b);
            b.setLocation(cell);
        }
    }

    // Add to global list
    public void addIntersection(Intersection i) {
        if (!intersections.contains(i)) {
            intersections.add(i);
        }
    }

    public void addRoad(Road r) {
        if (!roads.contains(r)) {
            roads.add(r);
            lanes.addAll(r.getLanesAtoB());
            lanes.addAll(r.getLanesBtoA());
        }
    }

    public void addLane(Lane l) {
        if (!lanes.contains(l)) {
            lanes.add(l);
        }
    }

    // Getters
    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public List<Intersection> getIntersections() {
        return intersections;
    }

    public List<Road> getRoads() {
        return roads;
    }

    public List<Lane> getLanes() {
        return lanes;
    }

    public GridCell[][] getGrid() {
        return grid;
    }
}
