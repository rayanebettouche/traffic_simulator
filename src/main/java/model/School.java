package model;

/**
 * Represents a school building
 */
public class School extends Buildings{

    /**
     * Constructor for a school
     *
     * @param width The width of the building
     * @param length The length of the building
     * @param x  The x coordinate of the building
     * @param y  The y coordinate of the building
     * @param imagePath   The path to the image representing the building
     */
    public School(int id, int width, int length, int x, int y){
        this.width = width;
        this.length = length;
        this.x = x;
        this.y = y;
        imagePath = "/school.png";
    }
    public School(int id, int width, int length, int x, int y, int roadSide) {
        this(id, width, length, x, y);
        this.roadSide = roadSide;
    }
    @Override
    public String getBuildingType() {
        return "School";
    }
    @Override
    public void select() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'select'");
    }
    
}
