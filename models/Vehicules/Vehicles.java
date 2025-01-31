import Utils.Direction;

public abstract class Vehicles{
    protected double width;
    protected double height;


    protected double accelerationSpeed;
    protected double decelerationSpeed;
    protected double maxSpeed;
    protected double speed;
    
    protected double speedSignBoard;  // speed on sign board 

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

    public void setFollowVehicles(Vehicles vehicle){
        followMode = true;
        followVehicles = vehicle;
    }

    public void desactiveFollowVehicles(){
        followMode = false;
        followVehicles = null;
    }

    public double getSpeed(){
        return speed;
    }

    public abstract void accelerate(double speedTarget);

    public boolean roll(){
        if (followMode){
            double speedTarget = Math.min(Math.min(speedSignBoard, followVehicles.getSpeed()), maxSpeed);
            accelerate(speedTarget);
        }
        else{
            double speedTarget = Math.min(speedSignBoard, maxSpeed);
            accelerate(speedTarget);
        }
        return true;
    }

    public void stop(){
        speed = 0;
    }

    

}