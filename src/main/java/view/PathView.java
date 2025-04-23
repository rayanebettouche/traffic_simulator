package view;

import model.Path;
import model.Road;
import model.Vehicules.Vehicles;

import javax.swing.*;
import java.awt.*;

public class PathView {
    public static void drawPath(Vehicles vehicles, Graphics2D g) {
        g.setColor(Color.green);
        g.setStroke(new BasicStroke(5));
        if (vehicles.getPath() == null)
            return;
        Path path = vehicles.getPath();
        for (Road road : path.getPath()) {
            if (road == path.getActualRoad()) {
                if(road.isVertical())
                    g.drawLine((int)vehicles.getX(),(int)vehicles.getY() ,(int) vehicles.getX(),(int)road.getEndIntersection().getCenter().getY());
                else
                g.drawLine((int)vehicles.getX(), (int)vehicles.getY() ,(int)road.getEndIntersection().getCenter().getX(), (int)vehicles.getY());
            }else{
                g.drawLine((int)road.getStartIntersection().getCenter().getX(),(int) road.getStartIntersection().getCenter().getY(),(int) road.getEndIntersection().getCenter().getX(), (int)road.getEndIntersection().getCenter().getY());
            }
        }
    }
}
