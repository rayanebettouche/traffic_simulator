package model.Vehicules;

import utils.Direction;

public abstract class Vehicles {
    protected double width;
    protected double length;

    protected double x;
    protected double y;
    protected Direction currentDirection;

    protected double accelerationSpeed;
    protected double maxSpeed;
    protected double speed;

    protected double speedSignBoard; // speed on sign board

    protected String imagePath;

    protected double consumption;

    protected double distanceTraveled;
    protected double timeStart;

    protected double safeDistance;
    protected boolean followMode;
    protected Vehicles followVehicles;

    protected int currentPriority = 1;

    protected int currentRoad;

    protected Direction turnDirection;

    public void setFollowVehicles(Vehicles vehicle) {
        followMode = true;
        followVehicles = vehicle;
    }

    public void desactiveFollowVehicles() {
        followMode = false;
        followVehicles = null;
    }

    public double getSpeed() {
        return speed;
    }

    public abstract void accelerate(double speedTarget);

    public boolean roll() {
        if (followMode) {
            double speedTarget = Math.min(Math.min(speedSignBoard, followVehicles.getSpeed()), maxSpeed);
            accelerate(speedTarget);
            move(speed);
        } else {
            double speedTarget = Math.min(speedSignBoard, maxSpeed);
            accelerate(speedTarget);
            move(speed);
        }
        return true;
    }

    protected void move(double speed) {
        if (speed <= 0)
            return;
        switch (currentDirection) {
            case SOUTH:
                y -= speed; //d = speed * deltaTime
                break;
            case NORTH:
                y += speed;
                break;
            case WEST:
                x -= speed;
                break;
            case EAST:
                x += speed;
                break;
        }
    }

    public void stop() {
        speed = 0;
    }

    public void changeRoad(int road) {
        currentRoad = road;
        // x = currentRoad.startX;
        // y = currentRoad.startY;
    }

}