package view;

import controller.MapEditorController;
import model.map.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MapPanel extends JPanel {
    private static final int MAX_LANE_PER_DIRECTION = 2;

    private final CityMap cityMap;
    private final MapEditorController controller;
    private final int cellSize = 40;

    public MapPanel(CityMap map, MapEditorController controller) {
        this.cityMap = map;
        this.controller = controller;

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
                repaint();
            }
        });
    }

    private void handleClick(int px, int py) {
        int x = px / cellSize;
        int y = py / cellSize;
        MapEditorController.Mode mode = controller.getMode();
        GridCell cell = cityMap.getCell(x, y);
        if (cell == null)
            return;

        switch (mode) {
            case PLACE_INTERSECTION:
                controller.placeIntersection(x, y);
                break;

            case CONNECT_ROAD:
                controller.connectIfApplicable(x, y);
                break;

            case EDIT_LANE:
                RoadSegment seg = cell.getRoadSegment();
                if (seg != null) {
                    Road road = seg.getParentRoad();
                    if (road != null) {
                        showLaneEditDialog(road);
                    }
                }
                break;

            default:
                break;
        }
    }

    private void showLaneEditDialog(Road road) {
        Intersection a = road.getA();
        Intersection b = road.getB();

        int ab = road.getLanesAtoB().size();
        int ba = road.getLanesBtoA().size();

        String aToBStr = JOptionPane.showInputDialog(
                this,
                "设置 " + a.getLocation().getX() + "," + a.getLocation().getY()
                        + " → " + b.getLocation().getX() + "," + b.getLocation().getY()
                        + " 的车道数（当前 " + ab + "）:",
                Integer.toString(ab));

        if (aToBStr == null)
            return;

        String bToAStr = JOptionPane.showInputDialog(
                this,
                "设置 " + b.getLocation().getX() + "," + b.getLocation().getY()
                        + " → " + a.getLocation().getX() + "," + a.getLocation().getY()
                        + " 的车道数（当前 " + ba + "）:",
                Integer.toString(ba));

        if (bToAStr == null)
            return;

        try {
            int newAB = Math.max(0, Integer.parseInt(aToBStr));
            int newBA = Math.max(0, Integer.parseInt(bToAStr));

            if (newAB > MAX_LANE_PER_DIRECTION || newBA > MAX_LANE_PER_DIRECTION) {
                JOptionPane.showMessageDialog(this, "每个方向最多支持 " + MAX_LANE_PER_DIRECTION + " 条车道。");
                return;
            }

            controller.setLaneCount(road, a, b, newAB);
            controller.setLaneCount(road, b, a, newBA);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "请输入有效的数字。");
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawGrid(g);
        drawRoads(g);
        drawIntersections(g);
    }

    private void drawGrid(Graphics g) {
        g.setColor(Color.LIGHT_GRAY);
        for (int i = 0; i <= cityMap.getWidth(); i++) {
            g.drawLine(i * cellSize, 0, i * cellSize, cityMap.getHeight() * cellSize);
        }
        for (int j = 0; j <= cityMap.getHeight(); j++) {
            g.drawLine(0, j * cellSize, cityMap.getWidth() * cellSize, j * cellSize);
        }
    }

    private void drawIntersections(Graphics g) {
        g.setColor(Color.BLUE);
        for (Intersection i : cityMap.getIntersections()) {
            GridCell cell = i.getLocation();
            int cx = cell.getX() * cellSize;
            int cy = cell.getY() * cellSize;
            g.fillOval(cx + 10, cy + 10, 20, 20);
        }
    }

    private void drawRoads(Graphics g) {
        for (Road road : cityMap.getRoads()) {
            GridCell a = road.getA().getLocation();
            GridCell b = road.getB().getLocation();
            int x1 = a.getX() * cellSize + cellSize / 2;
            int y1 = a.getY() * cellSize + cellSize / 2;
            int x2 = b.getX() * cellSize + cellSize / 2;
            int y2 = b.getY() * cellSize + cellSize / 2;

            g.setColor(Color.GRAY);
            g.drawLine(x1, y1, x2, y2);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(cityMap.getWidth() * cellSize, cityMap.getHeight() * cellSize);
    }
}
