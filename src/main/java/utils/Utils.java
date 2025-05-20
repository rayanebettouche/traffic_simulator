package utils;

import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.geom.Area;
import java.awt.geom.PathIterator;
import java.awt.geom.Point2D;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class providing methods for geometric shape processing
 */
public class Utils {

    /**
     * Splits a complex {@link Area} object into a list of simple {@link Polygon} objects
     * <p>
     * The method traverses the path segments of the given Area, extracting its contours as a list of polygons 
     * It handles path segments of type MOVE_TO, LINE_TO, and CLOSE
     * The resulting polygons correspond to the sub-areas within the original Area
     *
     * @param area the {@link Area} to be decomposed into polygons
     * @return an {@link ArrayList} of {@link Polygon} objects representing the decomposed area
     */
    public static ArrayList<Polygon> decoup_Area(Area area) {
        PathIterator iterator = area.getPathIterator(null);
        double[] coords = new double[6];
        List<List<Point2D.Double>> subPolygons = new ArrayList<>();
        List<Point2D.Double> currentPolygon = new ArrayList<>();
        ArrayList<Polygon> result = new ArrayList<>();

        while (!iterator.isDone()) {
            int type = iterator.currentSegment(coords);

            switch (type) {
                case PathIterator.SEG_MOVETO:

                    if (!currentPolygon.isEmpty()) {
                        subPolygons.add(new ArrayList<>(currentPolygon));
                        currentPolygon.clear();
                    }
                    currentPolygon.add(new Point2D.Double(coords[0], coords[1]));
                    break;

                case PathIterator.SEG_LINETO:
                    currentPolygon.add(new Point2D.Double(coords[0], coords[1]));
                    break;

                case PathIterator.SEG_CLOSE:

                    if (!currentPolygon.isEmpty()) {
                        currentPolygon.add(currentPolygon.get(0));
                        subPolygons.add(new ArrayList<>(currentPolygon));
                        currentPolygon.clear();
                    }
                    break;
            }

            iterator.next();
        }

        if (!currentPolygon.isEmpty()) {
            subPolygons.add(new ArrayList<>(currentPolygon));
        }

        // Affichage ou traitement

        for (List<Point2D.Double> polygon : subPolygons) {
            int[] x = new int[polygon.size()];
            int[] y = new int[polygon.size()];
            for (int i = 0; i < x.length; i++) {
                x[i] = (int) polygon.get(i).getX();
                y[i] = (int) polygon.get(i).getY();
            }
            result.add(new Polygon(x, y, polygon.size()));
        }
        return result;
    }

    /**
     * Returns a new {@link Polygon} by reducing the coordinates of the original polygon's points
     * <p>
     * Each point in the original polygon is shifted by subtracting the reduction amount from both
     * its x and y coordinates, effectively shrinking the polygon
     *
     * @param original the original {@link Polygon} to be reduced
     * @param reductionAmount the amount to reduce from each coordinate of the polygon's points
     * @return a new {@link Polygon} with reduced coordinates
     */
    public static Polygon reducePolygon(Polygon original, int reductionAmount) {
        Polygon reduced = new Polygon();
        for (int i = 0; i < original.npoints; i++) {
            int x = original.xpoints[i];
            int y = original.ypoints[i];
            
            // Réduire les points (simplement en réduisant l'offset sur les coordonnées)
            int newX = x - reductionAmount;
            int newY = y - reductionAmount;
            
            reduced.addPoint(newX, newY);
        }
        return reduced;
    }

}
