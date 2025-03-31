package model.Vehicules;

import model.Lane;
import model.Road;

public class Car extends Vehicles {
  
    public Car(int x, int y, Lane lane, Road road) {
        super(x, y, lane, road);
        width = 40;
        length = 100;
        accelerationSpeed = 20;
        maxSpeed = 120;
        imagePath = getImage();
        consumption = 4.6;
        safeDistance = 80;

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

    public String getImage(){
        if (this.currentLane == null) return null;
        String res = "";
        switch (currentLane.getDirection()) {
            case EAST:
                res = "/CarToEast.png";
                break;
            case WEST:
                res = "/CarToWest.png";
                break;
            case NORTH:
                res = "/CarToNorth.png";
                break;
            case SOUTH:
                res = "/CarToSouth.png";
                break;
        }
        return res;
    }

}
