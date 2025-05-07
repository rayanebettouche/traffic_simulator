package controller;

import model.*;
import java.util.*;

public class MapEditorController {
    private final CityMap cityMap;
    private final boolean[][] gridOccupied; // simulates the grid occupancy
    private final int gridWidth;
    private final int gridHeight;

    public MapEditorController(CityMap cityMap) {
        this.cityMap = cityMap;
        this.gridWidth = cityMap.getWidth();
        this.gridHeight = cityMap.getHeight();
        this.gridOccupied = new boolean[gridWidth][gridHeight];
    }

    // ------grid-based methods------
    private boolean isGridFree(int x, int y) {
        return x >= 0 && x < gridWidth && y >= 0 && y < gridHeight && !gridOccupied[x][y];
    }

    private void occupyGrid(int x, int y) {
        if (x >= 0 && x < gridWidth && y >= 0 && y < gridHeight) {
            gridOccupied[x][y] = true;
        }
    }

    private void freeGrid(int x, int y) {
        if (x >= 0 && x < gridWidth && y >= 0 && y < gridHeight) {
            gridOccupied[x][y] = false;
        }
    }

    // -----road operations-------
    public boolean addRoad(int id, String name, Intersection from, Intersection to,
            int speedLimit, int numLanes) {
        int x1 = from.getX();
        int y1 = from.getY();
        int x2 = to.getX();
        int y2 = to.getY();

        // only horizontal or vertical roads are allowed
        if (x1 != x2 && y1 != y2)
            return false;

        List<int[]> pathGrids = new ArrayList<>();
        if (x1 == x2) {
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                if (!isGridFree(x1, y))
                    return false;
                pathGrids.add(new int[] { x1, y });
            }
        } else {
            for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
                if (!isGridFree(x, y1))
                    return false;
                pathGrids.add(new int[] { x, y1 });
            }
        }
        Road road = new Road(id, name, from, to, speedLimit, numLanes, null);
        cityMap.getRoads().add(road);

        for (int[] grid : pathGrids) {
            occupyGrid(grid[0], grid[1]);
        }

        return true;
    }

    public boolean removeRoad(Road road) {
        if (!cityMap.getRoads().contains(road))
            return false;

        int x1 = road.getStartIntersection().getX();
        int y1 = road.getStartIntersection().getY();
        int x2 = road.getEndIntersection().getX();
        int y2 = road.getEndIntersection().getY();

        // free the grids occupied by the road
        if (x1 == x2) {
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                freeGrid(x1, y);
            }
        } else if (y1 == y2) {
            for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
                freeGrid(x, y1);
            }
        } else {
            // illegal road, should not happen
            System.out.println("Illegal road removal: not horizontal or vertical.");
            return false;
        }

        // remove the road from the city map
        cityMap.getRoads().remove(road);

        // remove the road from the intersections
        road.getStartIntersection().getOutgoingRoads().remove(road);
        road.getEndIntersection().getIncomingRoads().remove(road);

        return true;
    }

    // -----intersection operations-------
    public boolean addIntersection(int id, String name, int x, int y) {
        // checks if the intersection is already occupied and if the coordinates are
        // valid
        if (x < 0 || x >= gridWidth || y < 0 || y >= gridHeight)
            return false;
        if (!isGridFree(x, y))
            return false;

        // construct the intersection and add it to the city map
        Intersection intersection = new Intersection(id, name, x, y);
        cityMap.getIntersections().add(intersection);

        // marks the coordinate as used
        occupyGrid(x, y);

        return true;
    }

    public boolean removeIntersection(Intersection intersection) {
        if (!cityMap.getIntersections().contains(intersection))
            return false;

        // checks if the intersection is connected to any roads
        if (!intersection.getIncomingRoads().isEmpty() || !intersection.getOutgoingRoads().isEmpty()) {
            return false; // cannot remove an intersection with connected roads, need to remove roads
                          // first
        }

        cityMap.getIntersections().remove(intersection);

        freeGrid(intersection.getX(), intersection.getY());

        return true;
    }

}