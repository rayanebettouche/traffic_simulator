package controller;

import model.map.*;
import java.util.*;

public class MapEditorController {

    public enum Mode {
        PLACE_INTERSECTION,
        CONNECT_ROAD,
        EDIT_LANE,
        IDLE
    }

    private final CityMap cityMap;
    private Mode currentMode = Mode.IDLE;
    private Intersection selectedIntersection = null;

    public MapEditorController(CityMap map) {
        this.cityMap = map;
    }

    public void setMode(Mode mode) {
        this.currentMode = mode;
        selectedIntersection = null;
    }

    public Mode getMode() {
        return currentMode;
    }

    public void placeIntersection(int x, int y) {
        GridCell cell = cityMap.getCell(x, y);
        if (cell != null && cell.getIntersection() == null) {
            Intersection i = new Intersection();
            cityMap.placeIntersection(x, y, i);
        }
    }

    public void connectIfApplicable(int x, int y) {
        GridCell cell = cityMap.getCell(x, y);
        if (cell == null || cell.getIntersection() == null)
            return;

        if (selectedIntersection == null) {
            selectedIntersection = cell.getIntersection();
        } else {
            Intersection target = cell.getIntersection();
            if (selectedIntersection != target) {
                cityMap.buildRoadBetween(selectedIntersection, target);
            }
            selectedIntersection = null;
        }
    }

    /**
     * 设置一条 Road 某个方向上的 Lane 数量（会删除旧的）
     */
    public void setLaneCount(Road road, Intersection from, Intersection to, int count) {
        // 删除旧的
        cityMap.removeLanesFrom(road, from, to);

        // 重新创建新的
        List<Lane> lanes = road.setNumLanes(from, to, count);
        for (Lane l : lanes) {
            cityMap.addLane(l);
        }
    }
}
