package model.Vehicules;

import model.Road;

public class SportCar extends Vehicles {

    public SportCar(Road road){
        width = 24;
        length = 60;
        accelerationSpeed = 50;
        maxSpeed = 300;
        imagePath = "";
        consumption = 8.6;
        safeDistance = 90;
        currentRoad = road;
    }

    @Override
    public void accelerate(double speedTarget) {
        speed = speedTarget;
    }
    
}
