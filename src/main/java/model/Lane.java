package model;

import java.util.ArrayList;

import model.Vehicules.Vehicles;
import utils.Direction;

public class Lane {
    private Road road;
    private ArrayList<Vehicles> vehicles;
    private Direction direction;
    private int length;
    public static int LANE_WIDTH = 40;

    

    private int id;

    public Lane(Road road, int id) {
        this.road = road;
        length = (int) road.getLength();
        this.vehicles = new ArrayList<>();
        this.id = id;
        if (road.isVertical()) {
            switch (id) {
                case 1:
                    direction = Direction.SOUTH;
                    break;
                case 2:
                    direction = Direction.SOUTH;
                    break;
                case 3:
                    direction = Direction.NORTH;
                    break;

            }
        } else {
            switch (id) {
                case 1:
                    direction = Direction.EAST;
                    break;
                case 2:
                    direction = Direction.EAST;
                    break;
                case 3:
                    direction = Direction.WEST;
                    break;
            }
        }

    }

    

    public Road getRoad() {
        return road;
    }

    public void setRoad(Road road) {
        this.road = road;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public ArrayList<Vehicles> getVehicles() {
        return vehicles;
    }

    public void setVehicles(ArrayList<Vehicles> vehicles) {
        this.vehicles = vehicles;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    public static int getLANE_WIDTH() {
        return LANE_WIDTH;
    }

    public static void setLANE_WIDTH(int lANE_WIDTH) {
        LANE_WIDTH = lANE_WIDTH;
    }

}
