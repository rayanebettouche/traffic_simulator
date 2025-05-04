package view;

import model.map.*;

import javax.swing.*;
import java.awt.*;

public class LaneInfoPanel extends JPanel {

    private JLabel fromLabel;
    private JLabel toLabel;
    private JLabel roadLabel;
    private JLabel directionLabel;

    public LaneInfoPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createTitledBorder("Selected Lane"));

        fromLabel = new JLabel("From: ");
        toLabel = new JLabel("To: ");
        roadLabel = new JLabel("Road: ");
        directionLabel = new JLabel("Turn: ");

        add(Box.createVerticalStrut(10));
        add(fromLabel);
        add(Box.createVerticalStrut(10));
        add(toLabel);
        add(Box.createVerticalStrut(10));
        add(roadLabel);
        add(Box.createVerticalStrut(10));
        add(directionLabel);
    }

    public void setLane(Lane lane) {
        if (lane == null) {
            fromLabel.setText("From: ");
            toLabel.setText("To: ");
            roadLabel.setText("Road: ");
            directionLabel.setText("Turn: ");
        } else {
            Intersection from = lane.getFrom();
            Intersection to = lane.getTo();
            Road road = lane.getParentRoad();

            fromLabel.setText("From: " + coord(from));
            toLabel.setText("To: " + coord(to));
            roadLabel.setText("Road: " + coord(road.getA()) + " ↔ " + coord(road.getB()));
            directionLabel.setText("Turn: " + (lane.getTurnDirection() != null
                    ? lane.getTurnDirection().name()
                    : "(unassigned)"));
        }
        repaint();
    }

    private String coord(Intersection i) {
        GridCell cell = i.getLocation();
        return "(" + cell.getX() + "," + cell.getY() + ")";
    }
}
