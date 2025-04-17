package model.Vehicules;

import model.Lane;
import model.Road;

public class Car extends Vehicles {
  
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
        if (currentLane.getRoad().getDirection()==null) {
           return null;
        }
        String res = "";
        switch (currentLane.getRoad().getDirection()) {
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

    @Override
    public void resetImagePath() {
        imagePath=getImage();
    }

}
