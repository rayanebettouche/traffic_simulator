package model;

import java.util.Random;

/**
 * Represents an industrial building
 */
public class IndustrialBuilding extends Buildings {
    public static String[] imagePaths = {"/Factory1.png","/Factory2.png","/Factory3.png",};

    /**
     * Constructor for an industrial building
     *
     * @param width The width of the building
     * @param length The length of the building
     * @param x  The x coordinate of the building
     * @param y  The y coordinate of the building
     * @param imagePath   The path to the image representing the building
     */
    public IndustrialBuilding( double x, double y,double width,double height){
        super(x,y,width,height,null);
        this.imagePath=getRandomImage();
    }

    @Override
    public String getBuildingType() {
        return "IndustrialBuilding";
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
