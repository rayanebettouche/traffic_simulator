package model.Vehicules;

import model.Lane;
import model.Road;


/**
 * The {@code Car} class represents a standard vehicle in the traffic simulation
 * It extends the {@link Vehicles} class and defines specific dimensions, acceleration, speed, fuel consumption, and safety distance
 *
 * <p>The image of the car is dynamically set based on the direction of the lane it is in
 */
public class Car extends Vehicles {
  

    /**
     * Constructs a {@code Car} with the given position, lane, and road
     *
     * @param x the initial x-coordinate of the car
     * @param y the initial y-coordinate of the car
     * @param lane the lane in which the car is located
     * @param road the road on which the car is driving
     */
    public Car(int x, int y, Lane lane, Road road) {
        super(x, y, lane, road);
        width = 40;
        length = 100;
        accelerationSpeed = 20;
        maxSpeed = 5;
        imagePath = getImage();
        consumption = 4.6;
        safeDistance = 80;

    }

    /**
     * Immediately sets the car's speed to the given target speed
     *
     * @param speedTarget the desired speed to be set
     */
    @Override
    public void accelerate(double speedTarget) {
        speed = speedTarget;
    }
    
    /**
     * Returns the appropriate image path for the car depending on the direction of the lane it is currently in
     *
     * @return the path to the car image file, or {@code null} if the lane or direction is not defined
     */
    public String getImage(){
        
        if (this.currentLane == null) return null;
        if (currentLane.getDirection()==null) {
           return null;
        }
        String res = "";
        switch (currentLane.getDirection()) {
            case EAST:
                res = "/CarRight.png";
                break;
            case WEST:
                res = "/CarLeft.png";
                break;
            case NORTH:
                res = "/CarUp.png";
                break;
            case SOUTH:
                res = "/CarDown.png";
                break;
        }
        return res;
    }

    /**
     * Updates the car's image path to match its current lane direction
     * This method should be called whenever the car changes lane or direction
     */
    @Override
    public void resetImagePath() {
        imagePath=getImage();
    }

    /**
     * Returns the type of this vehicle as a string
     *
     * @return {@code "Car"} as the vehicle type
     */
    @Override
    public String getType() {
        return "Car";
    }

}
