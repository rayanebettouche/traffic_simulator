package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;

import model.Vehicules.Vehicles;

public class VehicleView extends JPanel {
    private Vehicles vehicles;
    static int counter = 0;

    public VehicleView(Vehicles vehicles) {
        setLayout(new BorderLayout());
        this.vehicles = vehicles;
        if (vehicles.getCurrentRoad().isVertical()) {
            setBounds((int) vehicles.getX(), (int) vehicles.getY(), (int) vehicles.getWidth(),
                    (int) vehicles.getLength());
        } else {
            setBounds((int) vehicles.getX(), (int) vehicles.getY(), (int) vehicles.getLength(),
                    (int) vehicles.getWidth());
            setOpaque(false);

        }
        //setBackground(Color.BLACK);
        revalidate();
        repaint();
    }

    public void update_size(double scale) {
        if (vehicles.getCurrentRoad().isHorizontal()) {
            setBounds((int) (vehicles.getX() * scale), (int) (vehicles.getY() * scale), (int) (vehicles.getLength() * scale),
                    (int) (vehicles.getWidth() * scale));
        }
        if (vehicles.getCurrentRoad().isVertical()) {
            setBounds((int) (vehicles.getX() * scale), (int) (vehicles.getY() * scale), (int) (vehicles.getWidth()* scale),
                    (int) (vehicles.getLength()*scale));
        }
        revalidate();
        repaint();
    }
    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);
        ImageIcon image = new ImageIcon(VehicleView.class.getResource(vehicles.getImagePath()));
        //gc.drawImage(image.getImage(), 0, 0, (int) vehicles.getWidth(), (int) vehicles.getLength(),
               // this);
        System.out.println("les position du vehiculee sont width :" + vehicles.getWidth() + " la height : "
                + vehicles.getLength());
    }
}
