package view;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

import model.Lane;
import model.Vehicules.Vehicles;

public class LaneView extends JPanel {
    private Lane lane;
    private ArrayList<VehicleView> vehicleViews;

    private int x;
    private int y;

    private double scale = 1;

    public LaneView(Lane lane, int x, int y) {
        super();
        this.lane = lane;
        this.x = x;
        this.y = y;
        setLayout(null);
        if (lane.getRoad().isVertical()) {
            setBounds(x, y, Lane.getLANE_WIDTH(), (int) lane.getRoad().getLength());
        } else {
            setBounds(x, y, lane.getLength(), Lane.getLANE_WIDTH());
        }
        setBorder(BorderFactory.createLineBorder(Color.WHITE));
        setBackground(Color.GRAY);
        vehicleViews = new ArrayList<>();
        revalidate();
        repaint();

    }

   
    public void update_size(double scale) {
        this.scale = scale;

        int newX = (int) Math.round(this.x * scale);
        int newY = (int) Math.round(this.y * scale);
        if (lane.getRoad().isVertical()) {
            setBounds(newX, newY, (int) (Lane.getLANE_WIDTH() * scale), (int) (lane.getRoad().getLength() * scale));
        } else {
            setBounds(newX, newY, (int) Math.round(lane.getLength() * scale),
                    (int) Math.round(Lane.getLANE_WIDTH() * scale));
        }
        if (vehicleViews == null)
            return;
        for (VehicleView vehicleView : vehicleViews) {
            vehicleView.update_size(scale);
        }
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics gc) {
        super.paintComponent(gc);
        ImageIcon ArrowImage = new ImageIcon(getClass().getResource(lane.getDirectionpath()));

        int imgWidth = getWidth() / 3;
        int imgHeight = getHeight() / 4;
        int x = (getWidth() - imgWidth) / 2;
        int y = (getHeight() - imgHeight) / 2;
        gc.drawImage(ArrowImage.getImage(), x, y, imgWidth, imgHeight, this);
        // voitures
        for (Vehicles vehicles : lane.getVehicles()) {
            ImageIcon vehicle_Image = new ImageIcon(getClass().getResource(vehicles.getImagePath()));

            imgWidth = lane.getRoad().isVertical() ?(int) (vehicles.getWidth() * scale)  :(int) (vehicles.getLength() * scale);
            imgHeight = lane.getRoad().isVertical() ?(int) (vehicles.getLength() * scale) :(int) (vehicles.getWidth() * scale);
            x = (int) ((vehicles.getX() - lane.getRoad().getStartIntersection().getX()) * scale);
            y = (int) ((vehicles.getY() - lane.getRoad().getStartIntersection().getY()) * scale);

            gc.drawImage(vehicle_Image.getImage(), x, y, imgWidth, imgHeight, this);
        }
    }
}
