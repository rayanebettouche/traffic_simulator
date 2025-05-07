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

    // grid-based methods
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

}