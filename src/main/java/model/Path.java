package model;

import java.util.List;

public class Path {
    private Point startPoint;
    private Point stopPoint;
    
    private List<Road> path; // the path of the vehicle
    private int actualPathIndex; // the actual index of the path of the vehicle

    public Path(Point startPoint, Point stopPoint, List<Road> path) {
        this.startPoint = startPoint;
        this.stopPoint = stopPoint;
        this.path = path;
    }

    public Point getStartPoint() {
        return startPoint;
    }

    public Point getStopPoint() {
        return stopPoint;
    }

    public List<Road> getPath() {
        return path;
    }

    public Road getActualRoad() {
        return path.get(actualPathIndex);
    }

    public Road getNextRoad() {
        return path.get(actualPathIndex + 1);
    }

    public void setActualPathIndex(int actualPathIndex) {
        this.actualPathIndex = actualPathIndex;
    }

    public int getActualPathIndex() {
        return actualPathIndex;
    }

    public void nextPath() {
        if (actualPathIndex < path.size() - 1) {
            actualPathIndex++;
        }
    }

    private double distanceToStopPoint(double x, double y){
        return Math.sqrt(Math.pow(stopPoint.getX() - x, 2) + Math.pow(stopPoint.getY() - y, 2));
    } 


    public boolean isEndOfPath(double x, double y) {
        return actualPathIndex == path.size() - 1 && distanceToStopPoint(x, y) <= 10;
    }

}
