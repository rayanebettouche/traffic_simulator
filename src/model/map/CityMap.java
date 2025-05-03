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
        grid = new GridCell[width][height];
        for (int i = 0; i < width; i++)
            for (int j = 0; j < height; j++)
                grid[i][j] = new GridCell(i, j);
    }

    public GridCell getCell(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height)
            return null;
        return grid[x][y];
    }

    public void placeIntersection(int x, int y, Intersection i) {
        getCell(x, y).setIntersection(i);
        intersections.add(i);
    }

    public void placeBuilding(int x, int y, Building b) {
        getCell(x, y).setBuilding(b);
    }

    public void addRoad(Road road) {
        roads.add(road);
        lanes.addAll(road.getAllLanes());

        // Set path cells for the road
        for (GridCell cell : road.getPathCells()) {
            RoadSegment segment = new RoadSegment();
            segment.setParentRoad(road);
            cell.setRoadSegment(segment);
        }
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
}
