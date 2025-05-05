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

    public GridCell getCell(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height)
            return null;
        return grid[x][y];
    }

    public void placeIntersection(int x, int y, Intersection i) {
        GridCell cell = getCell(x, y);
        if (cell != null && cell.getIntersection() == null) {
            cell.setIntersection(i);
            i.setLocation(cell);
            intersections.add(i);
        }
    }

    public void addRoad(Road road) {
        if (!roads.contains(road)) {
            roads.add(road);
            for (Lane l : road.getAllLanes()) {
                if (!lanes.contains(l))
                    lanes.add(l);
            }
        }
    }

    public void addLane(Lane lane) {
        if (!lanes.contains(lane)) {
            lanes.add(lane);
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

    // builds a path between two intersections

    /**
     * create a path between two intersections
     */
    public List<GridCell> buildPathBetween(Intersection a, Intersection b) {
        GridCell ca = a.getLocation();
        GridCell cb = b.getLocation();

        List<GridCell> path = new ArrayList<>();

        if (ca == null || cb == null)
            return path;

        int x1 = ca.getX(), y1 = ca.getY();
        int x2 = cb.getX(), y2 = cb.getY();

        if (x1 != x2 && y1 != y2) {
            // only horizontal or vertical path is allowed
            return path;
        }

        if (x1 == x2) {
            int step = y1 < y2 ? 1 : -1;
            for (int y = y1 + step; y != y2; y += step) {
                path.add(getCell(x1, y));
            }
        } else {
            int step = x1 < x2 ? 1 : -1;
            for (int x = x1 + step; x != x2; x += step) {
                path.add(getCell(x, y1));
            }
        }

        return path;
    }

    /**
     * create a road between two intersections and set the path cells
     */
    public Road buildRoadBetween(Intersection a, Intersection b) {
        List<GridCell> path = buildPathBetween(a, b);
        if (path.isEmpty()) {
            return null; // no valid path found
        }

        Road road = new Road(a, b);
        road.setPathCells(path);

        for (GridCell cell : path) {
            RoadSegment seg = new RoadSegment();
            seg.setParentRoad(road);
            cell.setRoadSegment(seg);
        }

        this.addRoad(road);
        return road;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void removeLanesFrom(Road road, Intersection from, Intersection to) {
        List<Lane> toRemove = new ArrayList<>();
        for (Lane l : lanes) {
            if (l.getParentRoad() == road &&
                    l.getFrom() == from &&
                    l.getTo() == to) {
                toRemove.add(l);
            }
        }
        lanes.removeAll(toRemove);
    }

    public List<Lane> getLanesFromTo(Intersection from, Intersection to) {
        List<Lane> result = new ArrayList<>();
        for (Road road : roads) {
            if (road.connects(from, to))
                for (Lane l : road.getAllLanes()) {
                    if (l.getFrom() == from && l.getTo() == to && result.contains(l) == false) {
                        result.add(l);
                    }
                }
        }
        return result;
    }

}
