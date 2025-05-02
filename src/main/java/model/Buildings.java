package model;

import java.awt.Rectangle;
import java.io.Serializable;

/**
 * Abstract class representing a building
 * This model contains the dimensions, position, and a path to an associated
 * image of the building
 */
public abstract class Buildings implements Selectable, Serializable{

    /** Width of the building */
    protected double width;

    /** Length of the building */
    protected double length;

    /** x coordinate of the building's position on the map */
    protected double x;

    /** y coordinate of the building's position on the map */
    protected double y;

    /** Path to the image file representing the building */
    protected String imagePath;
    protected int roadSide;

    public Buildings(double x, double y, double width, double length, String Imagepath) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.length = length;
    }

    private boolean selected = false; // is the building selected with the mouse

    /**
     * Get the width of the building
     * 
     * @return The width of the building
     */
    public double getWidth() {
        return width;
    }

    /**
     * Get the length of the building
     * 
     * @return The length of the building
     */
    public double getLength() {
        return length;
    }

    /**
     * Get the x coordinate of the building
     * 
     * @return The x coordinate on the map
     */
    public double getX() {
        return x;
    }

    /**
     * Get the y coordinate of the building
     * 
     * @return The y coordinate on the map
     */
    public double getY() {
        return y;
    }

    /**
     * Get the path to the image associated with the building
     * 
     * @return The path to the image file
     */
    public String getImagePath() {
        return imagePath;
    }

    abstract String getRandomImage();

    /**
     * Abstract method to retrieve the type of the building
     *
     * @return The type of the building as a string
     */
    public abstract String getBuildingType();

    // returns the area where the real building is placed ;
    public Rectangle get_building_rectangle() {
        int x = (int) this.x + roadSide;
        int y = (int) this.y + roadSide;
        int width = (int) this.width - 2 * roadSide;
        int height = (int) this.length - 2 * roadSide;
        return new Rectangle(x, y, width, height);
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public void setLength(double length) {
        this.length = length;
    }

    public void select(){
        selected = true;
    }

    /**
     * Deselects the building
     */
    @Override
    public void deselect() {
        selected = false;
    }

    /*
     * check if the building is selected
     */
    @Override
    public boolean isSelected() {
        return selected;
    }

}
