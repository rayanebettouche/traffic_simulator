package view;

import java.awt.BorderLayout;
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
        //ImageIcon image = new ImageIcon(VehicleView.class.getResource(vehicles.getImagePath()));
        JLabel label = null;
        if (vehicles.getCurrentRoad().isVertical()) {   
            setPreferredSize(new Dimension((int) getWidth(), (int) 100));
        } else {
            setPreferredSize(new Dimension((int) 100, (int) getWidth()));
        }

        // add(label, BorderLayout.CENTER);

        counter++;
        System.out.println("counter = " + counter);

    }

    public void update_size(double scale) {
        if (vehicles.getCurrentRoad().isHorizontal()) {
            setBounds();
        }
        if (vehicles.getCurrentRoad().isVertical()) {
            setBounds();
        }
        revalidate();
        repaint();
    }
    @Override
    protected void paintComponent(Graphics gc) {

        super.paintComponent(gc);
        ImageIcon image = new ImageIcon(VehicleView.class.getResource(vehicles.getImagePath()));
        gc.drawImage(image.getImage(), (int) vehicles.getX(), (int) vehicles.getY(),
                (int) vehicles.getWidth(),
                (int) vehicles.getLength(),
                this);

    }
}
