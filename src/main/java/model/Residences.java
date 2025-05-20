package model;

import java.io.Serializable;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.geom.Area;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import utils.ImageManager;

/**
 * Represents a collection of buildings (residences) located in a rectangular area
 * This class is responsible for managing the placement of different types of buildings
 *
 * <p>This class is used as a base class for residential-type zones in the city simulation
 */
public class Residences implements Serializable{

    /** List of buildings contained within the residence area */
    ArrayList<Buildings> buildings;

    private int x;
    private int y;
    private int width;
    private int height;

    /**
     * Represents the remaining free area in the residence zone, excluding areas occupied by buildings
     */
    private transient Area freeArea;

    /**
     * Constructs a new {@code Residences} object with the given position and size
     * If the class is not a subclass of {@code Garden}, it will automatically generate buildings
     *
     * @param x      The x-coordinate of the residence zone
     * @param y      The y-coordinate of the residence zone
     * @param width  The width of the residence zone
     * @param height The height of the residence zone
     */
    public Residences(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.buildings = new ArrayList<>();
        if (!(this instanceof Garden)) {
            this.buildings.addAll( genreate_buildings() );
        }
        this.freeArea = get_FreeArea();
    }

    // Getters and Setters
    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    /**
     * Generates a fixed layout of four buildings randomly chosen from subclasses of {@code Buildings}
     * Each building is placed in a quadrant of the residence area
     *
     * @return A list of newly generated {@code Buildings}
     */
    public ArrayList<Buildings> genreate_buildings() {
        ArrayList<Buildings> result = new ArrayList<>();
        result.add(get_Random_Building(x+10, y+10, (width / 2) - 5, (height / 2) - 5));
        result.add(get_Random_Building(x+width / 2 + 5, y+10, (width / 2) - 5, (height / 2) - 5));
        result.add(get_Random_Building(x+10, y+height / 2 + 5, (width / 2) - 5, (height / 2) - 5));
        result.add(get_Random_Building(x+width / 2 + 5, y+height / 2 + 5, (width / 2) - 5, (height / 2) - 5));
        return result;
    }

    /**
     * Computes the free area of the residence, excluding space occupied by buildings
     *
     * @return An {@code Area} object representing the unoccupied portion of the residence
     */
    private Area get_FreeArea() {
        Area area = new Area(new Rectangle(0, 0, width, height));
        for (Buildings buildings : buildings) {
            area.subtract(new Area(buildings.get_building_rectangle()));
        }
        return area;
    }

    /**
     * Randomly selects a type of building to be created at the given location and size
     *
     * @param x      X-coordinate of the building
     * @param y      Y-coordinate of the building
     * @param width  Width of the building
     * @param height Height of the building
     * @return A randomly chosen {@code Buildings} subclass instance
     */
    public Buildings get_Random_Building(double x, double y, double width, double height) {
        Random random = new Random();
        int rand = random.nextInt(5);
        switch (rand) {
            case 0:
                return new IndustrialBuilding(x, y, width, height);
            case 1:
                return new Mall(x, y, width, height);
            case 2:
                return new Hospital(x, y, width, height);
            case 3:
                return new School(x, y, width, height);
            case 4:
                return new House(x, y, width, height);

        }
        return null;

    }

    // Getters and Setters
    public ArrayList<Buildings> getBuildings() {
        return buildings;
    }

    public void setBuildings(ArrayList<Buildings> buildings) {
        this.buildings = buildings;
    }

    public Area getFreeArea() {
        return freeArea;
    }

    public void setFreeArea(Area freeArea) {
        this.freeArea = freeArea;
    }

}
