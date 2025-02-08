package model;

import java.util.List;

public class Path {
    private Point startPoint;
    private Point endPoint;
    
    private List<Road> path; // the path of the vehicle
    private int actualPathIndex; // the actual index of the path of the vehicle

    public Path(Point startPoint, Point endPoint, List<Road> path) {
        this.startPoint = startPoint;
        this.endPoint = endPoint;
        this.path = path;
    }

    public Point getStartPoint() {
        return startPoint;
    }

    public Point getEndPoint() {
        return endPoint;
    }

    public List<Road> getPath() {
        return path;
    }

    public Road getActualPath() {
        return path.get(actualPathIndex);
    }

    public Road getNextPath() {
        return path.get(actualPathIndex + 1);
    }

    public void setActualPathIndex(int actualPathIndex) {
        this.actualPathIndex = actualPathIndex;
    }

    public void nextPath() {
        if (actualPathIndex < path.size() - 1) {
            actualPathIndex++;
        }
    }

    public boolean isEndOfPath() {
        return actualPathIndex == path.size() - 1;
    }

}
