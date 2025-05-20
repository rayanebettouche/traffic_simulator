package utils;

import java.awt.Image;
import java.util.HashMap;
import java.util.Map;

import javax.swing.ImageIcon;

/**
 * Singleton class responsible for managing and caching images
 * <p>
 * This class loads images from resources and caches them in a map to avoid redundant loading of the same image multiple times
 */
public class ImageManager {

   /** Map storing cached images with their file path as the key */
    private Map<String, ImageIcon> imageMap;

    /** Instance of the ImageManager */
    private static ImageManager instance;

    /**
     *  Constructor of the ImageMananger
     */
    private ImageManager() {
        imageMap = new HashMap<>();
    }

    /**
     * Returns the instance of the ImageManager
     *
     * @return the instance of ImageManager
     */
    public static ImageManager getInstance() {
        if (instance == null) {
            instance = new ImageManager();
        }
        return instance;
    }

    /**
     * Loads an image from the specified resource path
     * <p>
     * If the image is already cached, it returns the cached ImageIcon
     * Otherwise, it loads the image, caches it, and returns it
     * <p>
     * 
     * @param imagePath the resource path of the image to load
     * @return the {@link ImageIcon} loaded from the resource path
     */
    public ImageIcon loadImage(String imagePath) {
        imageMap.clear();
       
        if (imageMap.containsKey(imagePath)) {
            return imageMap.get(imagePath);
        }
        ImageIcon imageIcon = new ImageIcon(getClass().getResource(imagePath));
    
        imageMap.put(imagePath, imageIcon);
        return imageIcon;
    }

    /**
     * Loads an image as an {@link Image} object from the specified resource path
     * <p>
     * This method delegates to {@link #loadImage(String)} and extracts the {@link Image}
     * from the returned {@link ImageIcon}
     *
     * @param imagePath the resource path of the image to load
     * @return the loaded {@link Image} object
     */
    public Image loadImageAsImage(String imagePath) {
        return loadImage(imagePath).getImage();
    }
}
