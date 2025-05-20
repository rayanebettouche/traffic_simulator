package model.Vehicules;

import model.Lane;
import model.Road;

public class Motorcycle extends Vehicles {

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

    @Override
    public void accelerate(double speedTarget) {
        speed = speedTarget;
    }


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

    @Override
    public void resetImagePath() {
        imagePath = getImage();
    }

    @Override
    public String getType() {
        return "Motorcycle";
    }

}