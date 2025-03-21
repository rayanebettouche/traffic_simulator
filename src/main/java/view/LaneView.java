package view;

import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import model.Lane;

public class LaneView extends JPanel {
    private Lane lane;

    public LaneView(Lane lane, int x, int y) {
        super();
        this.lane = lane;

        if (lane.getRoad().isVertical()) {
            setBounds(x, y, Lane.getLANE_WIDTH(), (int) lane.getRoad().getLength());
        } else {
            setBounds(x, y, lane.getLength(), Lane.getLANE_WIDTH());
        }

        setBorder(BorderFactory.createLineBorder(Color.WHITE));
        setBackground(Color.GRAY);
    }

    public void update_size(double scale) {
        if (lane.getRoad().isVertical()) {
            setBounds((int) (getX() * scale), (int) (getY() * scale), (int) (Lane.getLANE_WIDTH()),
                    (int) (lane.getRoad().getLength()));
        } else {
            setBounds((int) (getX() * scale), (int) (getY() * scale), (int) (lane.getLength()),
                    (int) (Lane.getLANE_WIDTH() ));
        }

    }
}
