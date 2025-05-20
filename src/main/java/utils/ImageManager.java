package utils;

import java.awt.Image;
import java.util.HashMap;
import java.util.Map;

import javax.swing.ImageIcon;

public class ImageManager {
   
    private Map<String, ImageIcon> imageMap;
    private static ImageManager instance;

   
    private ImageManager() {
        imageMap = new HashMap<>();
    }

    
    public static ImageManager getInstance() {
        if (instance == null) {
            instance = new ImageManager();
        }
        return instance;
    }

    public ImageIcon loadImage(String imagePath) {
        imageMap.clear();
       
        if (imageMap.containsKey(imagePath)) {
            return imageMap.get(imagePath);
        }
        ImageIcon imageIcon = new ImageIcon(getClass().getResource(imagePath));
    
        imageMap.put(imagePath, imageIcon);
        return imageIcon;
    }
    public Image loadImageAsImage(String imagePath) {
        return loadImage(imagePath).getImage();
    }
}
