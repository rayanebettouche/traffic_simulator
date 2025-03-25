package model.Vehicules;

import model.Lane;
import model.Road;

public class Truck extends Vehicles {
    public Truck(int x, int y, Lane lane, Road road) {
        super(x, y, lane, road);
        width = 24;
        length = 200;
        accelerationSpeed = 15;
        maxSpeed = 140;
        imagePath = "";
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
