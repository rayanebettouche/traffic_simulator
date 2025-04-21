package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Random;

import model.Vehicules.Ambulance;
import model.Vehicules.Car;
import model.Vehicules.Motorcycle;
import model.Vehicules.SportCar;
import model.Vehicules.Truck;
import model.Vehicules.Vehicles;
import utils.Direction;

public class Lane implements Serializable{
    private Road road;
    private ArrayList<Vehicles> vehicles;
    private Direction direction;
    private int length;
    public static int LANE_WIDTH = 65;
    private String directionpath;
    private int id;

    public Lane(Road road, int id) {
        this.road = road;
        length = (int) road.getLength();
        this.id = id;
        vehicles = new ArrayList<>();
        direction();
        if (direction == null) {
            System.out.println("la direction na pas etet initialise ");
            System.out.println("le nombre de vois est  :" + road.getNumLanes());
            System.out.println("les routes sont hhorizontale :" + road.isHorizontal());
            System.exit(1);
        }
        generate_Vehicles();

    }

    public void generate_Vehicles() {
        int counter = 0;
        Random random = new Random();
        while (counter <= length) {
            int rand = random.nextInt(0, 100);
            if (rand < 100) {
                if (road.isVertical()) {
                    switch (rand % 5) {
                        case 0:
                            Vehicles car = new Car(getX(), counter, this, road);
                            car.setX((LANE_WIDTH - car.getWidth()) / 2);

                            vehicles.add(car);
                            counter += car.getLength() + car.getSafeDistance();
                            break;
                        case 1:
                            Vehicles truck = new Truck(getX(), counter, this, road);
                            truck.setX((LANE_WIDTH - truck.getWidth()) / 2);
                            vehicles.add(truck);
                            counter += truck.getLength() + truck.getSafeDistance();
                            break;
                        case 2:
                            Vehicles motorcycle = new Motorcycle(getX(), counter, this, road);
                            motorcycle.setX((LANE_WIDTH - motorcycle.getWidth()) / 2);
                            vehicles.add(motorcycle);
                            counter += motorcycle.getLength() + motorcycle.getSafeDistance();
                            break;
                        case 3:
                            Vehicles sportCar = new SportCar(getX(), counter, this, road);
                            sportCar.setX((LANE_WIDTH - sportCar.getWidth()) / 2);
                            vehicles.add(sportCar);
                            counter += sportCar.getLength() + sportCar.getSafeDistance();
                            break;
                        case 4:
                            Vehicles ambulance = new Ambulance(getX(), counter, this, road);
                            ambulance.setX((LANE_WIDTH - ambulance.getWidth()) / 2);
                            vehicles.add(ambulance);
                            counter += ambulance.getLength() + ambulance.getSafeDistance();
                            break;
                    }
                } else {
                    switch (rand % 5) {
                        case 0:
                            Vehicles car = new Car(counter, getY(), this, road);
                            car.setY((LANE_WIDTH - car.getWidth()) / 2);
                            vehicles.add(car);
                            counter += car.getLength() + car.getSafeDistance();
                            break;
                        case 1:
                            Vehicles truck = new Truck(counter, getY(), this, road);
                            truck.setY((LANE_WIDTH - truck.getWidth()) / 2);
                            vehicles.add(truck);
                            counter += truck.getLength() + truck.getSafeDistance();
                            break;
                        case 2:
                            Vehicles motorcycle = new Motorcycle(counter, getY(), this, road);
                            motorcycle.setY((LANE_WIDTH - motorcycle.getWidth()) / 2);
                            vehicles.add(motorcycle);
                            counter += motorcycle.getLength() + motorcycle.getSafeDistance();
                            break;
                        case 3:
                            Vehicles sportCar = new SportCar(counter, getY(), this, road);
                            sportCar.setY((LANE_WIDTH - sportCar.getWidth()) / 2);
                            vehicles.add(sportCar);
                            counter += sportCar.getLength() + sportCar.getSafeDistance();
                            break;
                        case 4:
                            Vehicles ambulance = new Ambulance(counter, getY(), this, road);
                            ambulance.setY((LANE_WIDTH - ambulance.getWidth()) / 2);
                            vehicles.add(ambulance);
                            counter += ambulance.getLength() + ambulance.getSafeDistance();
                            break;
                    }
                }
            }
            counter += 10;

        }
    }

    public void direction() {
        if (road.getNumLanes() == 1 || road.getNumLanes() == 3) {
            if (road.isVertical()) {
                switch (id) {
                    case 1:
                        direction = Direction.SOUTH;
                        directionpath = "/DownArrow.png";
                        break;
                    case 2:
                        direction = Direction.SOUTH;
                        directionpath = "/DownArrow.png";
                        break;
                    case 3:
                        direction = Direction.NORTH;
                        directionpath = "/UpArrow.png";
                        break;
                }
            } else {
                switch (id) {
                    case 1:
                        direction = Direction.EAST;
                        directionpath = "/RightArrow.png";
                        break;
                    case 2:
                        direction = Direction.EAST;
                        directionpath = "/RightArrow.png";
                        break;
                    case 3:
                        direction = Direction.WEST;
                        directionpath = "/LeftArrow.png";
                        break;
                }
            }
        } else {
            if (road.isVertical()) {
                switch (id) {
                    case 1:
                        direction = Direction.SOUTH;
                        directionpath = "/DownArrow.png";
                        break;
                    case 2:
                        direction = Direction.NORTH;
                        directionpath = "/UpArrow.png";
                        break;
                }
            } else {
                switch (id) {
                    case 1:
                        direction = Direction.EAST;
                        directionpath = "/RightArrow.png";
                        break;
                    case 2:
                        direction = Direction.WEST;
                        directionpath = "/LeftArrow.png";
                        break;
                }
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

    int getX() {
        return road.getStartIntersection().getX() + (id - 1) * LANE_WIDTH;

    }

    int getY() {
        return road.getStartIntersection().getY() + (id - 1) * LANE_WIDTH;
    }

    public String getDirectionpath() {
        return directionpath;
    }

    public void setDirectionpath(String directionpath) {
        this.directionpath = directionpath;
    }

}
