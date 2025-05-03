package view;

import controller.SimulationController;
import model.map.CityMap;

import javax.swing.*;
import java.awt.*;

public class MapPanel extends JPanel {
    private final SimulationController controller;
    private final int cellSize = 25;

    public MapPanel(SimulationController controller) {
        this.controller = controller;
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawGrid(g);
    }

    private void drawGrid(Graphics g) {
        CityMap cityMap = controller.getCityMap();
        int rows = cityMap.getHeight();
        int cols = cityMap.getWidth();

        g.setColor(Color.LIGHT_GRAY);
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int x = col * cellSize;
                int y = row * cellSize;
                g.drawRect(x, y, cellSize, cellSize);
            }
        }
    }
}