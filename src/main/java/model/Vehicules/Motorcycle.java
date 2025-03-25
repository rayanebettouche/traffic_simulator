package model.Vehicules;

import model.Lane;
import model.Road;

public class Motorcycle extends Vehicles {

    public Motorcycle(int x, int y, Lane lane, Road road){
        super(x, y, lane, road);
        width = 10;
        length = 80;
        accelerationSpeed = 30;
        maxSpeed = 180;
        imagePath = "";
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
    
}