package model.Vehicules;

import model.Lane;
import model.Road;


/**
 * The {@code SportCar} class represents a high-performance vehicle in the traffic simulation 
 * It extends the {@link Vehicles} class 
 * and defines specific attributes such as size, acceleration, maximum speed, fuel consumption, and safe following distance
 *
 * <p>The sport car's image is dynamically determined based on the direction of the current lane it occupies
 */
public class SportCar extends Vehicles {

    /**
     * Constructs a {@code SportCar} with the specified initial position, lane, and road
     *
     * @param x the initial x-coordinate of the sport car
     * @param y the initial y-coordinate of the sport car
     * @param lane the lane where the sport car is located
     * @param road the road on which the sport car is driving
     */
    public SportCar(int x, int y, Lane lane, Road road) {
        super(x, y, lane, road);
        width = 50;
        length = 100;
        accelerationSpeed = 50;
        maxSpeed = 300;
        imagePath = getImage();
        consumption = 8.6;
        safeDistance = 150;
    }

    /**
     * Immediately sets the sportcar's speed to the specified target speed
     *
     * @param speedTarget the desired speed to be set
     */
    @Override
    public void accelerate(double speedTarget) {
        speed = speedTarget;
    }

    /**
     * Returns the image path corresponding to the direction of the current lane
     *
     * @return a {@code String} representing the image path, or {@code null} if the current lane or its direction is undefined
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
                res = "/SportCarRight.png";
                break;
            case WEST:
                res = "/SportCarLeft.png";
                break;
            case NORTH:
                res = "/SportCarUp.png";
                break;
            case SOUTH:
                res = "/SportCarDown.png";
                break;
        }
        return res;
    }

    /**
     * Updates the image path of the sport car based on its current lane direction
     */
    @Override
    public void resetImagePath() {
        imagePath = getImage();
    }

    /**
     * Returns the type of this vehicle as a string
     *
     * @return {@code "SportCar"} as the vehicle type
     */
    @Override
    public String getType() {
        return "SportCar";
    }
}
