package model.Vehicules;

import model.Lane;
import model.Road;


/**
 * The {@code Motorcycle} class represents a lightweight and agile vehicle in the traffic simulation
 * It extends the {@link Vehicles} class and defines its specific characteristics such as size, acceleration, speed,fuel consumption, 
 * and safety distance
 *
 * <p>The motorcycle's image is determined based on the direction of the current lane it is occupying
 */
public class Motorcycle extends Vehicles {


    /**
     * Constructs a {@code Motorcycle} with the specified position, lane, and roads
     *
     * @param x the initial x-coordinate of the motorcycle
     * @param y the initial y-coordinate of the motorcycle
     * @param lane the lane in which the motorcycle is located
     * @param road the road on which the motorcycle is driving
     */
    public Motorcycle(int x, int y, Lane lane, Road road) {
        super(x, y, lane, road);
        width = 30;
        length = 80;
        accelerationSpeed = 30;
        maxSpeed = 10;
        imagePath = getImage();
        consumption = 3;
        safeDistance = 60;
    }


    /**
     * Immediately sets the motorcycle's speed to the specified target speed
     *
     * @param speedTarget the desired speed to be set
     */
    @Override
    public void accelerate(double speedTarget) {
        speed = speedTarget;
    }

    /**
     * Returns the appropriate image path for the motorcycle depending on the direction of the lane it is currently in
     *
     * @return the path to the motorcycle image file, or {@code null} if the lane or direction is not defined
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
                res = "/MotoCycleRight.png";
                break;
            case WEST:
                res = "/MotoCycleLeft.png";
                break;
            case NORTH:
                res = "/MotoCycleUp.png";
                break;
            case SOUTH:
                res = "/MotoCycleDown.png";
                break;
        }
        return res;
    }

    /**
     * Updates the image path of the motorcycle according to its current lane direction
     */
    @Override
    public void resetImagePath() {
        imagePath = getImage();
    }

    /**
     * Returns the type of this vehicle as a string
     *
     * @return {@code "Motorcycle"} as the vehicle type
     */
    @Override
    public String getType() {
        return "Motorcycle";
    }

}