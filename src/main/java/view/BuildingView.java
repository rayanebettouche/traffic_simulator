package view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JPanel;

import model.Buildings;

public class BuildingView extends JPanel {
    Buildings building;

    public BuildingView(Buildings building) {
        super();
        this.building = building;
        setBackground(new Color(245, 245, 220));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);
        ImageIcon image = new ImageIcon(BuildingView.class.getResource(building.getImagePath()));
        gc.drawImage(image.getImage(), (int) building.getX(), (int) building.getY(), (int) building.getWidth(),
                (int) building.getLength(),
                this);

    }

}
