package model.Vehicules;

import model.Lane;
import model.Road;

public class Ambulance extends Vehicles {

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
            System.out.println("la direction est null");
            System.exit(1);
        }
        String res = "";
        switch (currentLane.getRoad().getDirection()) {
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

    @Override
    public void resetImagePath() {
        imagePath = getImage();
    }
}
