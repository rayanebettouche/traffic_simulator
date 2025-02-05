package model.Vehicules;

import model.Road;

public class Motorcycle extends Vehicles {

    public Motorcycle(Road road){
        width = 10;
        length = 40;
        accelerationSpeed = 30;
        maxSpeed = 180;
        imagePath = "";
        consumption = 3;
        safeDistance = 60;
        currentRoad = road;
    }

    @Override
    public void accelerate(double speedTarget) {
        speed = speedTarget;
    }
    
}