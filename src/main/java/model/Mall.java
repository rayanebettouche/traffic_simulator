package model;

import java.util.Random;

/**
 * Represents a mall building
 */
public class Mall extends Buildings {
    public static String[] imagePaths = {"/Mall1.png","/Mall2.png","/Mall3.png","/Mall4.png"};

    /**
     * Constructor for a mall
     *
     * @param width     The width of the building
     * @param length    The length of the building
     * @param x         The x coordinate of the building
     * @param y         The y coordinate of the building
     * @param imagePath The path to the image representing the building
     */
    public Mall(double x, double y, double width, double height) {
        super(x, y, width, height, null);
        this.imagePath = getRandomImage();

    }

    @Override
    public String getBuildingType() {
        return "Mall";
    }

    @Override
    String getRandomImage() {
        return imagePaths[new Random().nextInt(imagePaths.length)];

    }

    @Override
    public void select() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'select'");
    }
    
}
