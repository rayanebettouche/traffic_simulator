package model.Vehicules;

import model.Lane;
import model.Road;

public class SportCar extends Vehicles {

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

    @Override
    public void resetImagePath() {
        imagePath = getImage();
    }

    @Override
    public String getType() {
        return "SportCar";
    }
}
