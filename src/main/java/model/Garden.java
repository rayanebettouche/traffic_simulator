package model;

import java.util.Random;

public class Garden extends Residences {
    public static String[] imagePaths = { "/Garden1.png", "/Garden3.png", "/Garden2.png" };
    private String imagePath;

   

    public Garden(int x, int y, int width, int height) {
        super(x, y, width, height);
        this.imagePath = getRandomImage();
    }

    String getRandomImage() {
        return imagePaths[new Random().nextInt(imagePaths.length)];
    }
    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

}
