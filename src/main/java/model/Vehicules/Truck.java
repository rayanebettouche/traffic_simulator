package model.Vehicules;

import model.Lane;
import model.Road;

public class Truck extends Vehicles {
    
    public Truck(int x, int y, Lane lane, Road road) {
        super(x, y, lane, road);
        width = 100;
        length = 200;
        accelerationSpeed = 15;
        maxSpeed = 140;
        imagePath = getImage();
        consumption = 6.1;
        safeDistance = 160;
        currentRoad = road;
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
        String res = "";
        switch (currentLane.getDirection()) {
            case EAST:
                res = "/TruckToEast.png";
                break;
            case WEST:
                res = "/TruckToWest.png";
                break;
            case NORTH:
                res = "/TruckToNorth.png";
                break;
            case SOUTH:
                res = "/TruckToSouth.png";
                break;
        }
        return res;
    }
}
