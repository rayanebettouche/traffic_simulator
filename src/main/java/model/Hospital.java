package model;

/**
 * Represents a hospital building
 */
public class Hospital extends Buildings{

    /**
     * Constructor for a hospital
     *
     * @param width The width of the building
     * @param length The length of the building
     * @param x  The x coordinate of the building
     * @param y  The y coordinate of the building
     * @param imagePath   The path to the image representing the building
     */
    public Hospital(int width, int length, int x, int y){
        this.width = width;
        this.length = length;
        this.x = x;
        this.y = y;
        imagePath = "";
    }

    @Override
    public String getBuildingType() {
        return "Hospital";
    }
    
}
