package model.Vehicules;

import model.Lane;
import model.Road;

public class Ambulance extends Vehicles {
    public Ambulance(int x, int y, Lane lane, Road road) {
        super(x, y, lane, road);
        width = 40;
        length = 150;
        accelerationSpeed = 18;
        maxSpeed = 160;
        imagePath = "";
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
}
