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

public class Lane implements Selectable, Serializable{

    /** The road this lane belongs to */
    private Road road;

    /** List of vehicles currently on the lane */
    private ArrayList<Vehicles> vehicles;

    /** Direction of travel for this lane */
    private Direction direction;

    /** Length of the lane in pixels or units */
    private int length;

    /** Constant width of lanes */
    public static int LANE_WIDTH = 75;

    /** Path to the arrow image representing the lane's direction */
    private String directionpath;

    /** Id for this lane within the road */
    private int id;

    /** Intersection where the lane starts */
    private Intersection startIntersection;

    /** Intersection where the lane ends. */
    private Intersection endIntersection;

    /** Whether the lane is currently selected */
    private boolean selected;


    /**
     * Constructs a lane with specified road, ID, and start/end intersections
     * Initializes direction and generates vehicles along the lane
     *
     * @param road the road this lane belongs to
     * @param id unique identifier of the lane within the road
     * @param startIntersection the intersection where this lane starts
     * @param endIntersection the intersection where this lane ends
     */
    public Lane(Road road, int id, Intersection startIntersection, Intersection endIntersection) {
        this.road = road;
        length = (int) road.getLength();
        this.id = id;
        vehicles = new ArrayList<>();
        this.startIntersection = startIntersection;
        this.endIntersection = endIntersection;
        startIntersection.addOutgoingLane(this);
        endIntersection.addIncomingLane(this);
        this.direction = getInitialDirection();
        direction();
       
        
        generate_Vehicles();
        selected = false;

    }

    /**
     * Randomly generates vehicles (cars, trucks, motorcycles, sport cars, ambulances)
     * along the lane at spaced intervals, considering the lane orientation
     */
    public void generate_Vehicles() {
        int counter = 0;
        Random random = new Random();
        if (road.isHorizontal()) {
            counter = getX();
        } else {
            counter = getY();
        }
        while (counter <= length - 150) {
            int rand = random.nextInt(0, 1000);
            if (rand < 500) {
                if (road.isVertical()) {
                    switch (rand % 5) {
                        case 0:
                            Vehicles car = new Car(getX(), counter, this, road);
                            car.setX(getX() + (-car.getWidth() + LANE_WIDTH) / 2);
                            vehicles.add(car);
                            counter += car.getLength() + car.getSafeDistance();
                            break;
                        case 1:
                            Vehicles truck = new Truck(getX(), counter, this, road);
                            truck.setX(getX() + (-truck.getWidth() + LANE_WIDTH) / 2);
                            vehicles.add(truck);
                            counter += truck.getLength() + truck.getSafeDistance();
                            break;
                        case 2:
                            Vehicles motorcycle = new Motorcycle(getX(), counter, this, road);
                            motorcycle.setX(getX() + (-motorcycle.getWidth() + LANE_WIDTH) / 2);
                            vehicles.add(motorcycle);
                            counter += motorcycle.getLength() + motorcycle.getSafeDistance();
                            break;
                        case 3:
                            Vehicles sportCar = new SportCar(getX(), counter, this, road);
                            sportCar.setX(getX() + (-sportCar.getWidth() + LANE_WIDTH) / 2);
                            vehicles.add(sportCar);
                            counter += sportCar.getLength() + sportCar.getSafeDistance();
                            break;
                        case 4:
                            Vehicles ambulance = new Ambulance(getX(), counter, this, road);
                            ambulance.setX(getX() + (-ambulance.getWidth() + LANE_WIDTH) / 2);
                            vehicles.add(ambulance);
                            counter += ambulance.getLength() + ambulance.getSafeDistance();
                            break;
                    }
                } else {
                    switch (rand % 5) {
                        case 0:
                            Vehicles car = new Car(counter, getY(), this, road);
                            car.setY(getY() + (-car.getWidth() + LANE_WIDTH) / 2);
                            vehicles.add(car);
                            counter += car.getLength() + car.getSafeDistance();
                            break;
                        case 1:
                            Vehicles truck = new Truck(counter, getY(), this, road);
                            truck.setY(getY() + (-truck.getWidth() + LANE_WIDTH) / 2);
                            vehicles.add(truck);
                            counter += truck.getLength() + truck.getSafeDistance();
                            break;
                        case 2:
                            Vehicles motorcycle = new Motorcycle(counter, getY(), this, road);
                            motorcycle.setY(getY() + (-motorcycle.getWidth() + LANE_WIDTH) / 2);
                            vehicles.add(motorcycle);
                            counter += motorcycle.getLength() + motorcycle.getSafeDistance();
                            break;
                        case 3:
                            Vehicles sportCar = new SportCar(counter, getY(), this, road);
                            sportCar.setY(getY() + (-sportCar.getWidth() + LANE_WIDTH) / 2);
                            vehicles.add(sportCar);
                            counter += sportCar.getLength() + sportCar.getSafeDistance();
                            break;
                        case 4:
                            Vehicles ambulance = new Ambulance(counter, getY(), this, road);
                            ambulance.setY(getY() + (-ambulance.getWidth() + LANE_WIDTH) / 2);
                            vehicles.add(ambulance);
                            counter += ambulance.getLength() + ambulance.getSafeDistance();
                            break;
                    }
                }
            }
            counter += 10;
        }
    }

    /**
     * Updates the direction arrow image path based on the lane's current direction
     */
    public void direction() {
        switch (getDirection()) {
            case NORTH:
                directionpath = "/UpArrow.png";
                break;
            case SOUTH:
                directionpath = "/DownArrow.png";
                break;
            case WEST:
                directionpath = "/LeftArrow.png";
                break;
            case EAST:
                directionpath = "/RightArrow.png";
                break;

        }
    }

    // Getters and Setters

    public Intersection getStartIntersection() {
        return startIntersection;
    }

    public Intersection getEndIntersection() {
        return endIntersection;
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

    /**
     * Gets the direction of the lane.
     * 
     * @return le direction de lane
     */
    public Direction getInitialDirection() {
        int deltaX = endIntersection.getX() - startIntersection.getX();
        int deltaY = endIntersection.getY() - startIntersection.getY();

        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            return deltaX > 0 ? Direction.EAST : Direction.WEST;
        } else {
            return deltaY < 0 ? Direction.NORTH : Direction.SOUTH;
        }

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

    /**
     * Calculates and returns the x-coordinate of this lane on the map
     * 
     * @return the x coordinate
     */
    public int getX() {
        if (road.isVertical()) {
            return road.getStartIntersection().getX() + (id - 1) * LANE_WIDTH;
        } else {
            if (getDirection() == Direction.EAST) {
                return getStartIntersection().getX() + getStartIntersection().getWidth();
            } else {
                return getEndIntersection().getX() + getEndIntersection().getWidth();
            }
        }
    }

    /**
     * Calculates and returns the y-coordinate of this lane on the map
     * 
     * @return the y coordinate
     */
    public int getY() {
        if (road.isHorizontal()) {
            return road.getStartIntersection().getY() + (id - 1) * LANE_WIDTH;
        } else {
            if (getDirection() == Direction.SOUTH) {
                return getStartIntersection().getY() + getStartIntersection().getHeight();
            } else {
                return getEndIntersection().getY() + getEndIntersection().getHeight();
            }
        }
    }

    public String getDirectionpath() {
        return directionpath;
    }

    public void setDirectionpath(String directionpath) {
        this.directionpath = directionpath;
    }

    /**
     * Returns the central point of the lane for drawing vehicles or icons,
     * considering the lane orientation and the size of the image to be centered
     * 
     * @param imageWidth width of the image to center
     * @param imageHeight height of the image to center
     * @return the center point of the lane for the given image size
     */
    public java.awt.Point getCenter(int imageWidth, int imageHeight) {
        int x, y = 0;

        if (road.isVertical()) {
            x = this.getX() + ((Lane.getLANE_WIDTH() - imageWidth) / 2);
            y = this.getY() + (this.getRoad().getLength() - imageHeight) / 2;
        } else {
            x = this.getX() + (this.getRoad().getLength() - imageWidth) / 2;
            y = this.getY() + (Lane.getLANE_WIDTH() - imageHeight) / 2;
        }
        return new java.awt.Point(x, y);

    }

    /**
     * Marks this lane as selected
     */
    @Override
    public void select() {
        selected = true;
    }

    /**
     * Marks this lane as deselected
     */
    @Override
    public void deselect() {
        selected = false;
    }

    /**
     * Checks if this lane is currently selected
     * 
     * @return true if selected, false otherwise
     */
    @Override
    public boolean isSelected() {

        return selected;
    }

}
