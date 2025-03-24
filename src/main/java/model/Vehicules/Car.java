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

}
