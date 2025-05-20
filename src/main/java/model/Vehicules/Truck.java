package model.Vehicules;

import model.Lane;
import model.Road;

/**
 * The {@code Truck} class represents a heavy vehicle in the traffic simulation
 * It extends the {@link Vehicles} class and defines specific properties such as
 * dimensions, acceleration, maximum speed, fuel consumption, and safe following distance
 *
 * <p>The truck's image path is dynamically selected based on the current lane's direction
 */
public class Truck extends Vehicles {


    /**
     * Constructs a {@code Truck} with specified initial coordinates, lane, and road
     *
     * @param x the initial x-coordinate of the truck
     * @param y the initial y-coordinate of the truck
     * @param lane the lane where the truck is located
     * @param road the road on which the truck is driving
     */
    public Truck(int x, int y, Lane lane, Road road) {
        super(x, y, lane, road);
        width = 100;
        length = 200;
        accelerationSpeed = 15;
        maxSpeed = 7;
        imagePath = getImage();
        consumption = 6.1;
        safeDistance = 160;

    }


    /**
     * Immediately sets the truck's speed to the specified target speed
     *
     * @param speedTarget the desired speed to be set
     */
    @Override
    public void accelerate(double speedTarget) {
        speed = speedTarget;
    }

    /**
     * Returns the image path of the truck based on the direction of its current lane
     *
     * @return a {@code String} representing the image path, or {@code null} if lane or direction is undefined
     */
    public String getImage() {
        if (this.currentLane == null)
            return null;
        if (currentLane.getDirection() == null) {
            return null;
        }
        String res = "";
        switch (currentLane.getDirection()) {
            case EAST:
                res = "/TruckRight.png";
                break;
            case WEST:
                res = "/TruckLeft.png";
                break;
            case NORTH:
                res = "/TruckUp.png";
                break;
            case SOUTH:
                res = "/TruckDown.png";
                break;
        }
        return res;
    }

    /**
     * Updates the image path based on the current lane's direction
     */
    @Override
    public void resetImagePath() {
        imagePath = getImage();
    }


    /**
     * Returns the type of this vehicle
     *
     * @return the string "Truck"
     */
    @Override
    public String getType() {
        return "Truck";
    }
}
