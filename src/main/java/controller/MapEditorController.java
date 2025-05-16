package controller;

import model.*;
import model.Vehicules.Vehicles;

import java.util.*;

public class MapEditorController {
    private CityMap cityMap;
    private boolean[][] gridOccupied; // simulates the grid occupancy

    private final int gridWidth;
    private final int gridHeight;
    private final int defaultgridWidth = 2000;
    private final int defaultGridHeight = 1500;
    private CityMap updatedCity;
    public enum EditorMode {
        NONE,
        ADD_INTERSECTION,
        ADD_ROAD,
        ADD_VEHICLE,
        DELETE_COMPONENT
    }
    private EditorMode currentMode = EditorMode.NONE;

    public MapEditorController(CityMap cityMap) {
        this.cityMap = cityMap;
        if (cityMap == null) {
            this.cityMap = new CityMap();
            this.gridWidth = defaultgridWidth;
            this.gridHeight = defaultGridHeight;
        } else {

            this.gridWidth = cityMap.getWidth();
            this.gridHeight = cityMap.getHeight();
        }
        updatedCity = new CityMap();
        copyOriginalintoUpdated();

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
            int speedLimit, int numLanes, int directLanes) {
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
                if ((y != y1 && y != y2) && !isGridFree(x1, y))
                    return false;
                pathGrids.add(new int[] { x1, y });
            }
        } else {
            for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
                if ((x != x1 && x != x2) && !isGridFree(x, y1))
                    return false;
                pathGrids.add(new int[] { x, y1 });
            }
        }
        Road road = new Road(id, name, from, to, speedLimit, numLanes, directLanes, null);
        updatedCity.getRoads().add(road);

        for (int[] grid : pathGrids) {
            occupyGrid(grid[0], grid[1]);
        }

        return true;
    }

    public boolean removeRoad(Road road) {
        if (!updatedCity.getRoads().contains(road))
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
        updatedCity.getRoads().remove(road);

        // remove the road from the intersections
        road.getStartIntersection().getRoads().remove(road);
        road.getEndIntersection().getRoads().remove(road);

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
        updatedCity.getIntersections().add(intersection);

        // marks the coordinate as used
        occupyGrid(x, y);

        return true;
    }

    public boolean removeIntersection(Intersection intersection) {
        if (!updatedCity.getIntersections().contains(intersection))
            return false;

        // checks if the intersection is connected to any roads
        if (!intersection.getIncomingLanes().isEmpty() || !intersection.getOutgoingLanes().isEmpty()) {
            return false; // cannot remove an intersection with connected roads, need to remove roads
                          // first
        }

        updatedCity.getIntersections().remove(intersection);

        freeGrid(intersection.getX(), intersection.getY());

        return true;
    }

    // -----building operations-------
    public boolean addBuilding(Buildings building) {
        // TODO:adding buildings is not supported by the current version of the code

        // int x0 = (int) building.getX();
        // int y0 = (int) building.getY();
        // int w = (int) building.getWidth();
        // int h = (int) building.getLength();

        // for (int x = x0; x < x0 + w; x++) {
        // for (int y = y0; y < y0 + h; y++) {
        // if (!isGridFree(x, y))
        // return false;
        // }
        // }

        // for (int x = x0; x < x0 + w; x++) {
        // for (int y = y0; y < y0 + h; y++) {
        // occupyGrid(x, y);
        // }
        // }

        // cityMap.getResidences().(building);
        return true;
    }

    public boolean removeBuilding(Buildings building) {
        if (!cityMap.getResidences().stream()
                .anyMatch(r -> r.getBuildings().stream().anyMatch(b -> b == building)))
            return false;

        int x0 = (int) building.getX();
        int y0 = (int) building.getY();
        int w = (int) building.getWidth();
        int h = (int) building.getLength();

        for (int x = x0; x < x0 + w; x++) {
            for (int y = y0; y < y0 + h; y++) {
                freeGrid(x, y);
            }
        }

        cityMap.getResidences().stream().forEach(r -> r.getBuildings().remove(building));
        return true;
    }

    // -----vehicle operations-------
    public boolean addVehicle(Vehicles vehicle) {
        // TODO:why is currentLane of vehicle protected?

        Lane lane = vehicle.getCurrentLane();

        if (lane == null || !cityMap.getRoads().contains(vehicle.getCurrentRoad())) {
            return false; // vehicle's lane is not valid or the road is not in the city map
        }

        cityMap.getVehicles().add(vehicle);
        lane.getVehicles().add(vehicle);

        return true;
    }

    public void copyOriginalintoUpdated() {
        updatedCity.getIntersections().addAll(cityMap.getIntersections());
        updatedCity.getRoads().addAll(cityMap.getRoads());
        updatedCity.getVehicles().addAll(cityMap.getVehicles());
        updatedCity.getResidences().addAll(cityMap.getResidences());

    }

    public CityMap getUpdatedCity() {
        return updatedCity;
    }

    public void setUpdatedCity(CityMap updatedCity) {
        this.updatedCity = updatedCity;
    }

    public void clearMap() {
        updatedCity.getIntersections().clear();
        updatedCity.getRoads().clear();
        updatedCity.getVehicles().clear();
        updatedCity.getResidences().clear(); 

        for (int i = 0; i < gridOccupied.length; i++) {
            for (int j = 0; j < gridOccupied[0].length; j++) {
                gridOccupied[i][j] = false;
            }
        }
    }

    public void updateMap() {
        cityMap = updatedCity;
    }

    public boolean[][] getGridOccupied() {
        return gridOccupied;
    }

    public void setGridOccupied(boolean[][] gridOccupied) {
        this.gridOccupied = gridOccupied;
    }

    public EditorMode getCurrentMode() {
        return currentMode;
    }

    public void setCurrentMode(EditorMode currentMode) {
        this.currentMode = currentMode;
    }

    public Intersection getIntersectionAt(int x, int y) {
        for (Intersection i : updatedCity.getIntersections()) {
            if (i.getX() == x && i.getY() == y) {
                return i;
            }
        }
        return null;
    }
}