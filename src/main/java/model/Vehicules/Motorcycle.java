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

    @Override
    public void select() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'select'");
    }

    @Override
    public void deselect() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deselect'");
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

}