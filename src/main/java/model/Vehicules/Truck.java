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
}
