package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import model.Residences;

public class ResidenceView extends JPanel {
    private Residences residence;
    ArrayList<BuildingView> builgings;

    public ResidenceView(Residences residences) {
        super();
        this.residence = residences;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(Color.BLUE, 5));
        setBounds(residence.getX(), residence.getY(), residence.getWidth(), residence.getHeight());
    }

    public void update_size(double scale) {
        setBounds((int) (residence.getX() * scale), (int) (residence.getY() * scale),
                (int) (residence.getWidth() * scale),
                (int) (residence.getHeight() * scale));
        repaint();
        revalidate();
    }

}
