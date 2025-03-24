package view;

import model.*;
import model.TrafficLight.Light;
import model.TrafficLight.LightState;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/*
 * the view of the dierent trafficlight
 */
public class TrafficLightView extends JPanel{
    private ImageIcon redIcon;
    private ImageIcon yellowIcon;
    private ImageIcon greenIcon;
    private TrafficLight trafficLight;

    public TrafficLightView(TrafficLight trafficLight){
        this.trafficLight = trafficLight;
        setLayout(null);
        setOpaque(false);

        loadIcons();//load the images
        

    }

    private void loadIcons(){
        int panelWidth = 30;
        int panelHeight = 30;
        redIcon = new ImageIcon(new ImageIcon("src/main/resources/redlight.png")
        .getImage().getScaledInstance(panelWidth, panelHeight, Image.SCALE_SMOOTH));
        yellowIcon = new ImageIcon(new ImageIcon("src/main/resources/yellowlight.png")
        .getImage().getScaledInstance(panelWidth, panelHeight, Image.SCALE_SMOOTH));
        greenIcon = new ImageIcon(new ImageIcon("src/main/resources/greenlight.png")
        .getImage().getScaledInstance(panelWidth, panelHeight, Image.SCALE_SMOOTH));
    }

    protected void paintComponent(Graphics g){
        super.paintComponent(g);

        List<Light>lights = trafficLight.getLights();
        if(lights == null || lights.isEmpty()) {
            return;
        }
        
        Graphics2D g2d = (Graphics2D) g;
        int xoffset = 0; // let the light met horizontal

        for(Light light : lights) {
            ImageIcon iconToDraw;
            if(light.getCurrentState() == LightState.RED){
                iconToDraw = redIcon;
            }
            else if(light.getCurrentState() == LightState.YELLOW){
                iconToDraw = yellowIcon;
            }else{
                iconToDraw = greenIcon;
            }

            //draw the light
            if(iconToDraw != null){
                iconToDraw.paintIcon(this, g2d, xoffset, 0);
                xoffset += 35;
            }
        }
    }

    public void updateView(){
        repaint();
    }
}
