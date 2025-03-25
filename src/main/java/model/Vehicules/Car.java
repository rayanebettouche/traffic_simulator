package model.Vehicules;

import model.Lane;
import model.Road;

public class Car extends Vehicles {

    public Car(int x, int y, Lane lane, Road road) {
        super(x, y, lane, road);
        width = 24;
        length = 100;
        accelerationSpeed = 20;
        maxSpeed = 120;
        imagePath = "";
        consumption = 4.6;
        safeDistance = 80;
        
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
