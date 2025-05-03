package view;

import controller.MapEditorController;
import model.map.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MapPanel extends JPanel {

    private final CityMap cityMap;
    private final MapEditorController editorController;
    private final int cellSize = 40;

    public MapPanel(CityMap cityMap, MapEditorController controller) {
        this.cityMap = cityMap;
        this.editorController = controller;

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int x = e.getX() / cellSize;
                int y = e.getY() / cellSize;
                editorController.onCellClicked(x, y);
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // paints the background grid
        for (int i = 0; i <= cityMap.getWidth(); i++) {
            g.drawLine(i * cellSize, 0, i * cellSize, cityMap.getHeight() * cellSize);
        }
        for (int j = 0; j <= cityMap.getHeight(); j++) {
            g.drawLine(0, j * cellSize, cityMap.getWidth() * cellSize, j * cellSize);
        }

        // paints the intersections
        for (Intersection i : cityMap.getIntersections()) {
            GridCell cell = i.getLocation();
            int cx = cell.getX() * cellSize;
            int cy = cell.getY() * cellSize;
            g.setColor(Color.BLUE);
            g.fillOval(cx + 10, cy + 10, 20, 20);
        }

        // paints the roads
        for (Road road : cityMap.getRoads()) {
            GridCell from = road.getA().getLocation();
            GridCell to = road.getB().getLocation();

            int x1 = from.getX() * cellSize + cellSize / 2;
            int y1 = from.getY() * cellSize + cellSize / 2;
            int x2 = to.getX() * cellSize + cellSize / 2;
            int y2 = to.getY() * cellSize + cellSize / 2;
            g.setColor(Color.GRAY);
            g.drawLine(x1, y1, x2, y2);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(cityMap.getWidth() * cellSize, cityMap.getHeight() * cellSize);
    }
}
