package model.vehicle;

import model.map.Intersection;
import model.map.Lane;

import java.util.List;

public class Vehicle {
    private List<Lane> path;
    private int pathIndex = 0;

    private double positionOnLane = 0.0;
    private double maxSpeed = 15.0;
    private double currentSpeed = 0.0;

    private Lane currentLane = null; // current lane the vehicle is on

    public void setPath(List<Lane> path) {
        this.path = path;
        this.pathIndex = 0;
        this.positionOnLane = 0.0;

        if (path != null && !path.isEmpty()) {
            // is to begin with the first lane in the path
            currentLane = path.get(0);
            currentLane.getVehicles().add(this);
        }
    }

    public void update(double deltaTime, double simulationTime) {
        if (path == null || pathIndex >= path.size())
            return;

        currentSpeed = Math.min(currentSpeed + 3.0 * deltaTime, maxSpeed);
        double distanceToMove = currentSpeed * deltaTime;

        while (distanceToMove > 0 && pathIndex < path.size()) {
            Lane lane = path.get(pathIndex);
            double laneLength = lane.getLength();
            double remaining = laneLength - positionOnLane;

            if (distanceToMove < remaining) {
                positionOnLane += distanceToMove;
                distanceToMove = 0;
            } else {
                // 🚦⚠️ 正确位置：准备跨 Lane 时判断红绿灯
                Intersection nextIntersection = lane.getTo();
                boolean greenLight = true;

                if (nextIntersection != null && nextIntersection.getTrafficLightManager() != null) {
                    greenLight = nextIntersection.getTrafficLightManager().isGreen(lane);
                }

                if (!greenLight) {
                    // 🚨红灯，不换 lane，只移动到 lane 尾部
                    positionOnLane = laneLength - 0.1; // 安全距离
                    currentSpeed = 0.0;
                    return;
                }

                // ✅ 绿灯，执行换 lane
                if (currentLane != null) {
                    currentLane.getVehicles().remove(this);
                }

                distanceToMove -= remaining;
                pathIndex++;
                positionOnLane = 0.0;

                if (pathIndex < path.size()) {
                    currentLane = path.get(pathIndex);
                    currentLane.getVehicles().add(this);
                } else {
                    currentLane = null;
                    System.out.println("Vehicle reached destination.");
                    return;
                }
            }
        }
    }

    public Lane getCurrentLane() {
        return currentLane;
    }

    public double getPositionOnLane() {
        return positionOnLane;
    }
}
