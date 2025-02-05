package model.Vehicules;

public class Car extends Vehicles {

    public Car(int road){
        width = 24;
        length = 60;
        accelerationSpeed = 20;
        maxSpeed = 120;
        imagePath = "";
        consumption = 4.6;
        safeDistance = 80;
        currentRoad = road;
    }

    @Override
    public void accelerate(double speedTarget) {
        speed = speedTarget;
    }
    
}
