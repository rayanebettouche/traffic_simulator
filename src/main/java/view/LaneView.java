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

    public LaneView(Lane lane, int x, int y) {
        super();
        this.lane = lane;
        setLayout(null);
        if (lane.getRoad().isVertical()) {
            setBounds(x, y, Lane.getLANE_WIDTH(), (int) lane.getRoad().getLength());
        } else {
            setBounds(x, y, lane.getLength(), Lane.getLANE_WIDTH());
        }
        setBorder(BorderFactory.createLineBorder(Color.WHITE));
        setBackground(Color.GRAY);
        vehicleViews = new ArrayList<>();
        addVehicleviews();
        drawVehicles();
        revalidate();
        repaint();
        System.out.println("le nombre de roadview dans la routes sont :" + vehicleViews.size());
    }

    public void addVehicleviews() {
        if (lane.getVehicles().isEmpty()) {
            return;
        }
        for (Vehicles vehicles : lane.getVehicles()) {
            vehicleViews.add(new VehicleView(vehicles));
        }
    }

    public void drawVehicles() {
        if (vehicleViews == null)
            return;
        for (VehicleView view : vehicleViews) {
            
            add(view);
        }
    }

    public void update_size(double scale) {
        int newX = (int) Math.round(getX() * scale);
        int newY = (int) Math.round(getY() * scale);
        if (lane.getRoad().isVertical()) {
            setBounds(newX, newY, Lane.getLANE_WIDTH(), (int) Math.round(lane.getRoad().getLength() * scale));
        } else {
            setBounds(newX, newY, (int) Math.round(lane.getLength() * scale), Lane.getLANE_WIDTH());
        }
        if (vehicleViews == null)
            return;
        for (VehicleView vehicleView : vehicleViews) {
            int x = vehicleView.getX();
            int y = vehicleView.getY();
            int width = vehicleView.getWidth();
            int height = vehicleView.getHeight();
            vehicleView.setBounds(Math.round(x), Math.round(y), Math.round(width), Math.round(height));
        }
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

    }
}
