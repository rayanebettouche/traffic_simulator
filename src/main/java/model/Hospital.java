package model;

import java.util.Random;

/**
 * Represents a hospital building
 */
public class Hospital extends Buildings {

    public static String[] imagePaths = {"/Hospital1.png","/Hospital2.png","/Hospital3.png"};

    /**
     * Constructor for a hospital
     *
     * @param width     The width of the building
     * @param length    The length of the building
     * @param x         The x coordinate of the building
     * @param y         The y coordinate of the building
     * @param imagePath The path to the image representing the building
     */
    public Hospital(double x, double y,double width,double height) {
        super((int) x, (int) y, width, height,null);
        this.imagePath=getRandomImage();
    }

    @Override
    public String getBuildingType() {
        return "Hospital";
    }

    @Override
    String getRandomImage() {
                return imagePaths[new Random().nextInt(imagePaths.length)];
    }

    public void select() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'select'");
    }

}
