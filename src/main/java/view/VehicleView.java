package view;

import java.awt.Color;
import java.awt.Graphics;

import javax.swing.ImageIcon;
import javax.swing.JPanel;

import model.Road;
import model.Vehicules.Vehicles;

public class VehicleView extends JPanel {
    private Vehicles vehicles;

    public VehicleView(Vehicles vehicles) {
        this.vehicles = vehicles;
        setBounds((int) vehicles.getX(), (int) vehicles.getY(), (int) vehicles.getWidth(), (int) vehicles.getLength());
        setBackground(Color.RED);
    }

    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);

        // ImageIcon image = new
        // ImageIcon(VehicleView.class.getResource(vehicles.getImagePath()));
        // System.out.println("je suis dans la methode paint component de vehicles
        // view");
        // System.out.println("il ya un vehicule de (x;y): " + vehicles.getX() + " " +
        // vehicles.getY()
        // + "width ; height : " + vehicles.getWidth() + " " + vehicles.getLength());
        // gc.drawImage(image.getImage(), (int) vehicles.getX(), (int) vehicles.getY(),
        // (int) vehicles.getWidth(),
        // (int) vehicles.getLength(),
        // this);

    }
}
