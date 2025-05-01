package controller;

import model.map.CityMap;

public class SimulationController {
    private CityMap cityMap;

    public SimulationController() {
        cityMap = new CityMap(20, 20); // 20x20 by default
    }

    public CityMap getCityMap() {
        return cityMap;
    }
}