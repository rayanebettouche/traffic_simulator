package view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

import model.Buildings;

public class BuildingView extends JPanel {
    Buildings building;

    public BuildingView(Buildings building) {
        super();
        this.building = building;
        setBackground(new Color(245, 245, 220));
        setBounds((int) building.getX(), (int) building.getY(), (int) building.getWidth(), (int) building.getLength());
        setBorder(BorderFactory.createLineBorder(Color.BLUE));
        revalidate();
        repaint();
    }

    public void update_size(double scale) {
        setBounds((int) (building.getX() * scale), (int) (building.getY() * scale), (int) (building.getWidth() * scale),
                (int) (building.getLength() * scale));
        repaint();
        revalidate();
    }

    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);
        ImageIcon image = new ImageIcon(BuildingView.class.getResource(building.getImagePath()));
        // System.out.println("je suis dans la methode paint component de building
        // view");
        // System.out.println("il ya un building de (x;y): " + building.getX() + " " +
        // building.getY()
        // + "width ; height : " + building.getWidth() + " " + building.getLength());
        gc.drawImage(image.getImage(), 0, 0, (int) building.getWidth(),
                (int) building.getLength(),
                this);

    }

}
