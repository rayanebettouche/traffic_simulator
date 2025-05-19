package controller;

import model.*;
import model.Vehicules.Vehicles;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

/**
 * Controller class for the Map Editor, manages interactions with a CityMap
 * instance, including grid occupancy, intersections, roads, vehicles,
 * and buildings
 *
 * Provides methods for adding and removing components and tracking the current editing mode
 */
public class MapEditorController {
    private CityMap cityMap;
    private boolean[][] gridOccupied; // simulates the grid occupancy

    private final int gridWidth;
    private final int gridHeight;
    private final int defaultgridWidth = 2000;
    private final int defaultGridHeight = 1500;
    private CityMap updatedCity;
    private String selectedVehicleType;

    /**
     * Enumeration for the different editor interaction modes
     */
    public enum EditorMode {
        NONE,
        ADD_INTERSECTION,
        ADD_ROAD,
        ADD_VEHICLE,
        DELETE_COMPONENT
    }
    private EditorMode currentMode = EditorMode.NONE;


    /**
     * Constructs a MapEditorController for a given CityMap
     * Initializes grid occupancy and makes a working copy of the original map
     *
     * @param cityMap The CityMap to be edited
     */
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

    /**
     * Checks if a specific grid cell is free
     *
     * @param x The X coordinate
     * @param y The Y coordinate
     * @return True if the grid cell is free, false otherwise
     */
    public boolean isGridFree(int x, int y) {
        return x >= 0 && x < gridWidth && y >= 0 && y < gridHeight && !gridOccupied[x][y];
    }

    /**
     * Marks a specific grid cell as occupied
     */
    private void occupyGrid(int x, int y) {
        if (x >= 0 && x < gridWidth && y >= 0 && y < gridHeight) {
            gridOccupied[x][y] = true;
        }
    }

    /**
     * Frees a occupied grid cell
     */
    private void freeGrid(int x, int y) {
        if (x >= 0 && x < gridWidth && y >= 0 && y < gridHeight) {
            gridOccupied[x][y] = false;
        }
    }

    // -----road operations-------

    /**
     * Adds a new horizontal or vertical road between two intersections
     *
     * @return True if the road was successfully added, false if not
     */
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

    /**
     * Removes a road from the updated city map and frees the associated grid cells
     *
     * @param road The road to remove
     * @return True if successfully removed, false otherwise
     */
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

        // Remove lanes from intersections
        if (road.getLanes() != null) {
            for (Lane lane : road.getLanes()) {
                road.getStartIntersection().getOutgoingLanes().remove(lane);
                road.getEndIntersection().getIncomingLanes().remove(lane);
            }
        }

        // Remove from intersections
        road.getStartIntersection().getRoads().remove(road);
        road.getEndIntersection().getRoads().remove(road);


        // remove the road from the city map
        updatedCity.getRoads().remove(road);

        // remove the road from the intersections
        road.getStartIntersection().getRoads().remove(road);
        road.getEndIntersection().getRoads().remove(road);

        return true;
    }

    // -----intersection operations-------

    /**
     * Adds an intersection to the map if the position is free and valid
     *
     * @return True if successfully added, false otherwise
     */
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

    /**
     * Removes an intersection from the map if it's not connected to any roads
     *
     * @param intersection The intersection to remove
     * @return True if removed false otherwise
     */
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

    /**
     * Adds a vehicle to the map and assigns it to a lane
     *
     * @param vehicle The vehicle to add
     * @return True if the vehicle was added successfully, false otherwise
     */
    public boolean addVehicle(Vehicles vehicle) {
        // TODO:why is currentLane of vehicle protected?

        Lane lane = vehicle.getCurrentLane();

        if (lane == null || !updatedCity.getRoads().contains(vehicle.getCurrentRoad())) {
            return false; // vehicle's lane is not valid or the road is not in the city map
        }

        updatedCity.getVehicles().add(vehicle);
        lane.getVehicles().add(vehicle);

        return true;
    }

     /**
     * Creates a copy of the original city map in updatedCity
     */
    public void copyOriginalintoUpdated() {
        updatedCity.getIntersections().addAll(cityMap.getIntersections());
        updatedCity.getRoads().addAll(cityMap.getRoads());
        updatedCity.getVehicles().addAll(cityMap.getVehicles());
        updatedCity.getResidences().addAll(cityMap.getResidences());

    }

    /**
     * Returns the current updated city map
     *
     * @return The CityMap
     */
    public CityMap getUpdatedCity() {
        return updatedCity;
    }

    /**
     * Sets a new city map
     *
     * @param updatedCity The new CityMap
     */
    public void setUpdatedCity(CityMap updatedCity) {
        this.updatedCity = updatedCity;
    }

    /**
     * Clears all elements from the city map and resets the grid
     */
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

    /**
     * Saves changes from the map back into the original city map
     */
    public void updateMap() {
        cityMap = updatedCity;
    }

    /**
     * Returns the grid occupancy array
     */
    public boolean[][] getGridOccupied() {
        return gridOccupied;
    }

    /**
     * Sets the grid occupancy state
     */
    public void setGridOccupied(boolean[][] gridOccupied) {
        this.gridOccupied = gridOccupied;
    }

    /**
     * Gets the current editing mode
     *
     * @return the current EditorMode
     */
    public EditorMode getCurrentMode() {
        return currentMode;
    }

    /**
     * Sets the current editing mode
     *
     * @param currentMode The mode to switch to
     */
    public void setCurrentMode(EditorMode currentMode) {
        this.currentMode = currentMode;
    }

    /**
     * Gets the intersection located at a specific grid position
     *
     * @param x The X coordinate
     * @param y The Y coordinate
     * @return The Intersection at that position or null if none
     */
    public Intersection getIntersectionAt(int x, int y) {
        for (Intersection i : updatedCity.getIntersections()) {
            if (i.getX() == x && i.getY() == y) {
                return i;
            }
        }
        return null;
    }

    /**
     * Gets the selected vehicle type
     */
    public String getSelectedVehicleType() {
        return selectedVehicleType;
    }

    /**
     * Sets the selected vehicle type
     *
     * @param selectedVehicleType The vehicle type string
     */
    public void setSelectedVehicleType(String selectedVehicleType) {
        this.selectedVehicleType = selectedVehicleType;
    }

    /**
     * Retrieves the road located at the specified grid coordinates
     * @param x The X coordinate
     * @param y The Y coordinate
     * @return The road object located at the specified coordinates or null if no road found
     */
    public Road getRoadAt(int x, int y) {
        for (Road road : updatedCity.getRoads()) {
            int x1 = road.getStartIntersection().getX();
            int y1 = road.getStartIntersection().getY();
            int x2 = road.getEndIntersection().getX();
            int y2 = road.getEndIntersection().getY();

            if (x1 == x2 && x == x1 && y >= Math.min(y1, y2) && y <= Math.max(y1, y2)) {
                return road;
            }

            if (y1 == y2 && y == y1 && x >= Math.min(x1, x2) && x <= Math.max(x1, x2)) {
                return road;
            }
        }
        return null;
    }

    public void saveMapToFile(String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            CityMap map = getUpdatedCity();

            // Save intersections
            writer.write("INTERSECTIONS\n");
            for (Intersection i : map.getIntersections()) {
                writer.write(i.getId() + "," + i.getName() + "," + i.getX() + "," + i.getY() + "\n");
            }

            // Save roads
            writer.write("ROADS\n");
            for (Road r : map.getRoads()) {
                int directLanes = (int) r.getLanes().stream()
                    .filter(lane -> lane.getStartIntersection() == r.getStartIntersection())
                    .count();

                writer.write(r.getId() + "," + r.getName() + "," +
                            r.getStartIntersection().getId() + "," +
                            r.getEndIntersection().getId() + "," +
                            r.getMaxSpeed() + "," +
                            r.getNumLanes() + "," +
                            directLanes + "\n");
            }

            // Save vehicles
            writer.write("VEHICLES\n");
            for (Vehicles v : map.getVehicles()) {
                writer.write(v.getType() + "," + (int) v.getX() + "," + (int) v.getY() + v.getCurrentRoad().getId() + "," 
             + v.getCurrentLane().getId() + "\n");
            }

            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}