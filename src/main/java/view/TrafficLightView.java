package view;

import model.*;
import model.TrafficLight.Light;
import model.TrafficLight.LightState;
import utils.Direction;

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
    private boolean isHorizontal;

    public TrafficLightView(TrafficLight trafficLight , boolean isHorizontal){
        this.trafficLight = trafficLight;
        this.isHorizontal = isHorizontal;
        setLayout(null);
        setOpaque(false);

        loadIcons();//load the images
        

    }

    private void loadIcons(){
        int panelWidth = 10;
        int panelHeight = 10;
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
        int yoffset = 0;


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

            double rotationAngle = 0;
            //for the right light
            if (light.getType() == TrafficLight.SignalType.RIGHT) {
                if (light.getCurrentState() == TrafficLight.LightState.RED) {
                    rotationAngle = Math.toRadians(180);
                } else if (light.getCurrentState() == TrafficLight.LightState.GREEN ||
                           light.getCurrentState() == TrafficLight.LightState.YELLOW) {
                    rotationAngle = Math.toRadians(90);
                }
            }
            //for the left light
            if (light.getType() == TrafficLight.SignalType.LEFT) {
                if (light.getCurrentState() == TrafficLight.LightState.RED) {
                    rotationAngle = Math.toRadians(0);
                } else if (light.getCurrentState() == TrafficLight.LightState.GREEN ||
                           light.getCurrentState() == TrafficLight.LightState.YELLOW) {
                    rotationAngle = Math.toRadians(-90);
                }
            }
            //for the straight light
            if (light.getType() == TrafficLight.SignalType.STRAIGHT) {
                if (light.getCurrentState() == TrafficLight.LightState.RED) {
                    rotationAngle = Math.toRadians(90);
                } else if (light.getCurrentState() == TrafficLight.LightState.GREEN ||
                           light.getCurrentState() == TrafficLight.LightState.YELLOW) {
                    rotationAngle = Math.toRadians(0);
                }
            }

            int w = iconToDraw.getIconWidth();
            int h = iconToDraw.getIconHeight();
            java.awt.geom.AffineTransform old = g2d.getTransform();
            if(isHorizontal){
                g2d.translate(xoffset + w / 2, h / 2);
                xoffset += 15;
            }else{
                g2d.translate(w / 2, yoffset + h / 2);
                yoffset += 15;
            }
            g2d.rotate(rotationAngle);
            iconToDraw.paintIcon(this, g2d, -w / 2, -h / 2);
            g2d.setTransform(old);

        }
    }

    public void updateView(){
        repaint();
    }
}
