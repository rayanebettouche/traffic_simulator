package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

import controller.Selector.SELECTABLE;
import controller.SelectorEditor;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import model.Buildings;
import model.CityMap;

public class BuildingView extends JPanel {
    Buildings building;
    private SelectorEditor selectorEditor;

    public BuildingView(Buildings building, CityMap cityMap) {
        super();
        this.building = building;
        this.selectorEditor = new SelectorEditor(cityMap);
        setBackground(new Color(245, 245, 220));
        setBounds((int) building.getX(), (int) building.getY(), (int) building.getWidth(), (int) building.getLength());
        // setBorder(BorderFactory.createLineBorder(Color.BLUE));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectorEditor.handleSelectable(building, SELECTABLE.BUILDING);
                System.out.println("Building selected: " + building.getBuildingType());
                repaint();
            }
        });
        revalidate();
        repaint();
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

        // Draw a red border if selected
        if (selectorEditor.isSelected()) {
            gc.setColor(Color.RED);
            ((Graphics2D) gc).setStroke(new BasicStroke(3));
            gc.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
        }

    }

}
