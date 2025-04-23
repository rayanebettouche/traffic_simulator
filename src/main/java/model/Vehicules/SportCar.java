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
        safeDistance = 200;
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
}
