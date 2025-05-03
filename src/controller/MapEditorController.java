package controller;

import model.map.*;

public class MapEditorController {

    public enum Mode {
        PLACE_INTERSECTION,
        CONNECT_ROAD,
        IDLE
    }

    private final CityMap cityMap;
    private Mode currentMode = Mode.IDLE;

    private Intersection selectedIntersection = null; // starting point for road connection

    public MapEditorController(CityMap cityMap) {
        this.cityMap = cityMap;
    }

    public void setMode(Mode mode) {
        this.currentMode = mode;
        selectedIntersection = null; // clear selection when mode changes
    }

    public Mode getMode() {
        return currentMode;
    }

    public void onCellClicked(int x, int y) {
        GridCell cell = cityMap.getCell(x, y);
        if (cell == null)
            return;

        switch (currentMode) {
            case PLACE_INTERSECTION:
                if (cell.getIntersection() == null) {
                    Intersection i = new Intersection();
                    cityMap.placeIntersection(x, y, i);
                }
                break;

            case CONNECT_ROAD:
                if (cell.getIntersection() != null) {
                    if (selectedIntersection == null) {
                        selectedIntersection = cell.getIntersection();
                    } else {
                        Intersection target = cell.getIntersection();
                        if (selectedIntersection != target) {
                            cityMap.buildRoadBetween(selectedIntersection, target);
                        }
                        selectedIntersection = null; // reset selection after connecting
                    }
                }
                break;

            default:
                break;
        }
    }
}
