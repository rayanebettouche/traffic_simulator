package model.map;

import java.util.*;

public class Road {
    private final Intersection A;
    private final Intersection B;

    private final List<Lane> lanesAtoB = new ArrayList<>();
    private final List<Lane> lanesBtoA = new ArrayList<>();

    private List<GridCell> pathCells = new ArrayList<>(); // List of cells that make up the road

    public Road(Intersection A, Intersection B) {
        this.A = A;
        this.B = B;
        A.addConnectedRoad(this);
        B.addConnectedRoad(this);
    }

    public Intersection getA() {
        return A;
    }

    public Intersection getB() {
        return B;
    }

    public boolean connects(Intersection i1, Intersection i2) {
        return (i1 == A && i2 == B) || (i1 == B && i2 == A);
    }

    public void addLaneAtoB(Lane l) {
        lanesAtoB.add(l);
    }

    public void addLaneBtoA(Lane l) {
        lanesBtoA.add(l);
    }

    public List<Lane> getLanesAtoB() {
        return lanesAtoB;
    }

    public List<Lane> getLanesBtoA() {
        return lanesBtoA;
    }

    public List<Lane> getAllLanes() {
        List<Lane> all = new ArrayList<>();
        all.addAll(lanesAtoB);
        all.addAll(lanesBtoA);
        return all;
    }

    public void setPathCells(List<GridCell> pathCells) {
        this.pathCells = pathCells;
    }

    public List<GridCell> getPathCells() {
        return pathCells;
    }

    public List<Lane> setNumLanes(Intersection from, Intersection to, int count) {
        List<Lane> created = new ArrayList<>();

        List<Lane> list = (from == A) ? lanesAtoB : lanesBtoA;
        list.clear(); // clear existing lanes
        for (int i = 0; i < count; i++) {
            Lane lane = new Lane(from, to, null, this);
            list.add(lane);
            created.add(lane); // return the created lanes for further processing
        }

        return created; // the controller will handle the rest
    }

}
