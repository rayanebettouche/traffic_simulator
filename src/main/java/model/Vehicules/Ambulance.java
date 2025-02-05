package model.Vehicules;

import model.Road;

public class Ambulance extends Vehicles {
    public Ambulance(Road road){
        width = 40;
        length = 100;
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
}
