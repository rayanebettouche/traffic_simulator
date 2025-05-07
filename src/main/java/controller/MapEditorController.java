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

}