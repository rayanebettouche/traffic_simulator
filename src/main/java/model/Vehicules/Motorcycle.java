package model.Vehicules;

import model.Lane;
import model.Road;

public class Motorcycle extends Vehicles {

    public Motorcycle(int x, int y, Lane lane, Road road){
        super(x, y, lane, road);
        width = 10;
        length = 80;
        accelerationSpeed = 30;
        maxSpeed = 180;
        imagePath = "";
        consumption = 3;
        safeDistance = 60;
    }
   
    @Override
    public void accelerate(double speedTarget) {
        speed = speedTarget;
    }
    
}