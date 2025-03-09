package model;

import java.io.*;
import model.Vehicules.Vehicles;

/**
 * This class is responsible for saving and loading the state of the simulation
 */
public class Save {
    private static final String SAVE_FILE = "citymapsave.txt";

    /**
     * Saves the current state of the game in text file
     * 
     * @param cityMap The CityMap containing the data to be saved
     */
    public static void save(CityMap cityMap) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SAVE_FILE))) {
            // Save intersections
            writer.write("# Intersections: ID Name X Y\n");
            for (Intersection inter : cityMap.getIntersections()) {
                writer.write(inter.getId() + " " + inter.getName() + " " + inter.getX() + " " + inter.getY() + "\n");
            }

            // Save roads
            writer.write("# Roads: ID Name Start_ID End_ID MaxSpeed Lanes Length Lights\n");
            for (Road road : cityMap.getRoads()) {
                writer.write(road.getId() + " " + road.getName() + " " + road.getStartIntersection().getId() + " " + road.getEndIntersection().getId() + " "
                        + road.getMaxSpeed() + " " + road.getNumLanes() + " " + road.getLength() + " " + road.hasTrafficLight() + "\n");
            }

            // Save vehicles
            writer.write("# Vehicles: X Y Speed Road_ID Type\n");
            for (Vehicles vehicle : cityMap.getVehicles()) {
                writer.write(vehicle.getX() + " " + vehicle.getY() + " " + vehicle.getSpeed() + " " + vehicle.getCurrentRoad().getId() + " " + vehicle.getClass().getSimpleName() + "\n");
            }

            System.out.println("Save successful in " + SAVE_FILE);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads a saved simulation state from the text file
     * 
     * @return The CityMap containing the loaded data
     */
    //public static CityMap load() {
        //return CityMap.makeExample();
    //}
}