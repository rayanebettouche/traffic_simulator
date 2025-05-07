package controller;

import model.*;
import java.util.*;

public class MapEditorController {
    private final CityMap cityMap;
    private final boolean[][] gridOccupied; // simulates the grid occupancy
    private final int gridWidth;
    private final int gridHeight;

    public MapEditorController(CityMap cityMap, int width, int height) {
        this.cityMap = cityMap;
        this.gridWidth = width;
        this.gridHeight = height;
        this.gridOccupied = new boolean[width][height];
    }

}