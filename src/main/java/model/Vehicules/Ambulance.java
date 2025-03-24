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
}
