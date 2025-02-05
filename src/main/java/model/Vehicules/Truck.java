package model.Vehicules;

import model.Road;

public class Truck extends Vehicles {
    public Truck(Road road){
        width = 24;
        length = 120;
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
