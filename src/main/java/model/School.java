package model;

import java.util.Random;

/**
 * Represents a school building
 */
public class School extends Buildings {
    public static String[] imagePaths = {"/School1.png"};

    /**
     * Constructor for a school
     *
     * @param width     The width of the building
     * @param length    The length of the building
     * @param x         The x coordinate of the building
     * @param y         The y coordinate of the building
     * @param imagePath The path to the image representing the building
     */
    public School(double x, double y, double width, double height) {
        super((int) x, (int) y, width, height, null);
        this.imagePath = getRandomImage();

    }

    @Override
    public String getBuildingType() {
        return "School";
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
