package model.map;

import java.util.*;

public class Road {
    private final Intersection A, B;
    private List<Lane> lanesAtoB = new ArrayList<>();
    private List<Lane> lanesBtoA = new ArrayList<>();

    public Road(Intersection A, Intersection B) {
        this.A = A;
        this.B = B;
    }

    public List<Lane> getLanesAtoB() {
        return lanesAtoB;
    }

    public List<Lane> getLanesBtoA() {
        return lanesBtoA;
    }
}