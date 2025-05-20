package model.Vehicules;

import model.Lane;
import model.Road;


/**
 * The {@code Ambulance} class represents an emergency vehicle in the traffic simulation
 * It extends the {@link Vehicles} class and overrides behavior to match that of
 * a real-world ambulance, including higher acceleration and maximum speed
 * 
 * <p>The ambulance has a specific image depending on its direction and may
 * override movement behavior in the future to allow for priority-based movement
 */
public class Ambulance extends Vehicles {


    /**
     * Constructs an {@code Ambulance} with the given position, lane, and road.
     *
     * @param x the initial x-coordinate of the ambulance
     * @param y the initial y-coordinate of the ambulance
     * @param lane the lane in which the ambulance is driving
     * @param road the road associated with the ambulance
     */
    public Ambulance(int x, int y, Lane lane, Road road) {
        super(x, y, lane, road);
        width = 50;
        length = 150;
        accelerationSpeed = 18;
        maxSpeed = 160;
        imagePath = getImage();
        consumption = 6;
        safeDistance = 170;
        currentRoad = road;
    }


    /**
     * Immediately sets the ambulance's speed to the target speed, bypassing gradual acceleration
     *
     * @param speedTarget the speed to set
     */
    @Override
    public void accelerate(double speedTarget) {
        speed = speedTarget;
    }

    /**
     * Returns the appropriate image path for the ambulance depending on the direction of the lane it is currently in
     *
     * @return the path to the ambulance image file, or {@code null} if the lane or direction is not defined
     */
    public String getImage() {
        if (this.currentLane == null)
            return null;
        if (currentLane.getDirection() == null) {
            System.out.println("la direction est null");
            System.exit(1);
        }
        String res = "";
        switch (currentLane.getDirection()) {
            case EAST:
                res = "/AmbulanceRight.png";
                break;
            case WEST:
                res = "/AmbulanceLeft.png";
                break;
            case NORTH:
                res = "/AmbulanceUp.png";
                break;
            case SOUTH:
                res = "/AmbulanceDown.png";
                break;
        }
        return res;
    }

    /**
     * Updates the image path based on the current direction of the lane
     * This method is typically used when the vehicle changes direction or lane
     */
    @Override
    public void resetImagePath() {
        imagePath = getImage();
    }

    /**
     * Returns the type of this vehicle as a string
     *
     * @return {@code "Ambulance"} as the type name
     */
    @Override
    public String getType() {
        return "Ambulance";
    }
}
