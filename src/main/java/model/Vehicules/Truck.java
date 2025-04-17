package model.Vehicules;

import model.Lane;
import model.Road;

public class Truck extends Vehicles {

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

    @Override
    public void accelerate(double speedTarget) {
        speed = speedTarget;
    }

    @Override
    public void select() {

    }

    @Override
    public void deselect() {

    }

    @Override
    public boolean isSelected() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'isSelected'");
    }

    public String getImage() {
        if (this.currentLane == null)
            return null;
        if (currentLane.getRoad().getDirection() == null) {
            return null;
        }
        String res = "";
        switch (currentLane.getRoad().getDirection()) {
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

    @Override
    public void resetImagePath() {
        imagePath = getImage();
    }
}
