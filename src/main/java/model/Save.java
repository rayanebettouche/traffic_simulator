package model;

import java.io.*;


/**
 * Class for saving in a file and loading from the file the CityMap object 
 * This class uses Java serialization to store and retrieve the game state
 */
public class Save {
    private static final String SAVE_FILE = "citymap.sav";

    /**
     * Saves the CityMap object to a file
     *
     * @param cityMap cityMap object to be saved
     */
    public static void save(CityMap cityMap) {
        System.out.println("Saving intersections: " + cityMap.getIntersections().size() + " items");
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            out.writeObject(cityMap);
            System.out.println("Sauvegardé");
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    /**
     * Loads the CityMap object from the save file
     *
     * @return loaded CityMap object
     */
    public static CityMap load() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(SAVE_FILE))) {
            return (CityMap) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println(e.getMessage());
            return null;
        }
    }
}
