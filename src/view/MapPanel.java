package view;

import controller.MapEditorController;
import controller.VehicleController;
import model.map.*;
import model.vehicle.Vehicle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;
import java.util.ArrayList;

public class MapPanel extends JPanel {

    private final CityMap cityMap;
    private final MapEditorController controller;

    private LaneInfoPanel infoPanel;

    private final int baseCellSize = 40;
    private double scale = 1.0;

    private boolean constructedView = false;

    private VehicleController vehicleController = null;

    private static class EditorLane {
        Lane lane;
        Line2D screenLine;
    }

    private final List<EditorLane> drawnLanes = new ArrayList<>();
    private EditorLane selectedLane = null;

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

        addMouseWheelListener(e -> {
            if (e.getPreciseWheelRotation() < 0) {
                setScale(Math.min(scale * 1.1, 4.0));
            } else {
                setScale(Math.max(scale * 0.9, 0.25));
            }
        });
    }

    public void setLaneInfoPanel(LaneInfoPanel panel) {
        this.infoPanel = panel;
    }

    public void setConstructedView(boolean flag) {
        this.constructedView = flag;
        repaint();
    }

    public void setVehicleController(VehicleController vc) {
        this.vehicleController = vc;
    }

    public void setScale(double newScale) {
        this.scale = newScale;
        selectedLane = null;
        if (infoPanel != null)
            infoPanel.setLane(null);
        revalidate();
        repaint();
    }

    private int cellSize() {
        return (int) (baseCellSize * scale);
    }

    private void handleClick(int px, int py) {
        for (EditorLane el : drawnLanes) {
            if (el.screenLine.ptSegDist(px, py) < 6) {
                selectedLane = el;
                if (infoPanel != null) {
                    infoPanel.setLane(el.lane);
                }
                repaint();
                return;
            }
        }

        int x = px / cellSize();
        int y = py / cellSize();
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
        }

        repaint();
    }

    private void showLaneEditDialog(Road road) {
        Intersection a = road.getA();
        Intersection b = road.getB();

        int ab = road.getLanesAtoB().size();
        int ba = road.getLanesBtoA().size();

        String aToBStr = JOptionPane.showInputDialog(
                this, "Set number of lanes from " + coord(a) + " → " + coord(b) + " (current: " + ab + "):", ab);
        if (aToBStr == null)
            return;

        String bToAStr = JOptionPane.showInputDialog(
                this, "Set number of lanes from " + coord(b) + " → " + coord(a) + " (current: " + ba + "):", ba);
        if (bToAStr == null)
            return;

        try {
            int newAB = Math.max(0, Integer.parseInt(aToBStr));
            int newBA = Math.max(0, Integer.parseInt(bToAStr));

            controller.setLaneCount(road, a, b, newAB);
            controller.setLaneCount(road, b, a, newBA);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number format.");
        }
    }

    private String coord(Intersection i) {
        GridCell cell = i.getLocation();
        return "(" + cell.getX() + "," + cell.getY() + ")";
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawGrid(g);
        drawRoads(g);
        drawIntersections(g);

        drawnLanes.clear();

        if (constructedView) {
            paintConstructedView(g);
        } else {
            painteditview(g);
        }

        if (selectedLane != null) {
            g.setColor(Color.YELLOW);
            Stroke oldStroke = g.getStroke();
            g.setStroke(new BasicStroke((float) (3 * scale)));
            g.draw(selectedLane.screenLine);
            g.setStroke(oldStroke);
        }

        if (constructedView) {
            drawTrafficLights(g);
        }

        drawVehicles(g);
    }

    private void drawVehicles(Graphics2D g) {
        if (vehicleController == null)
            return;
        g.setColor(Color.BLACK);

        for (Vehicle v : vehicleController.getVehicles()) {
            Lane lane = v.getCurrentLane();
            if (lane == null)
                continue;

            Point pFrom = centerPoint(lane.getFrom().getLocation());
            Point pTo = centerPoint(lane.getTo().getLocation());

            double ratio = v.getPositionOnLane() / lane.getLength();
            int x = (int) (pFrom.x + (pTo.x - pFrom.x) * ratio);
            int y = (int) (pFrom.y + (pTo.y - pFrom.y) * ratio);

            int r = (int) (5 * scale);
            g.fillOval(x - r, y - r, 2 * r, 2 * r);
        }
    }

    private void drawGrid(Graphics2D g) {
        g.setColor(Color.LIGHT_GRAY);
        for (int i = 0; i <= cityMap.getWidth(); i++) {
            int x = i * cellSize();
            g.drawLine(x, 0, x, cityMap.getHeight() * cellSize());
        }
        for (int j = 0; j <= cityMap.getHeight(); j++) {
            int y = j * cellSize();
            g.drawLine(0, y, cityMap.getWidth() * cellSize(), y);
        }
    }

    private void drawIntersections(Graphics2D g) {
        g.setColor(Color.BLUE);
        for (Intersection i : cityMap.getIntersections()) {
            GridCell cell = i.getLocation();
            int cx = cell.getX() * cellSize();
            int cy = cell.getY() * cellSize();
            g.fillOval(cx + cellSize() / 4, cy + cellSize() / 4, cellSize() / 2, cellSize() / 2);
        }
    }

    private void drawRoads(Graphics2D g) {
        g.setColor(Color.GRAY);
        for (Road road : cityMap.getRoads()) {
            GridCell a = road.getA().getLocation();
            GridCell b = road.getB().getLocation();
            Point p1 = centerPoint(a);
            Point p2 = centerPoint(b);
            g.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
    }

    private void drawEditingLanes(Graphics2D g) {
        for (Road road : cityMap.getRoads()) {
            drawLanes(g, road);
        }
    }

    private void drawConstructedLanes(Graphics2D g) {
        // Future: use turn direction color coding
        drawEditingLanes(g);
    }

    private void drawLanes(Graphics2D g, Road road) {
        List<Lane> lanesAB = road.getLanesAtoB();
        List<Lane> lanesBA = road.getLanesBtoA();
        int total = lanesAB.size() + lanesBA.size();
        if (total == 0)
            return;

        Color[] laneColors = { Color.RED, Color.ORANGE, Color.GREEN, Color.CYAN, Color.MAGENTA };
        double offsetStep = 6 * scale;

        GridCell aCell = road.getA().getLocation();
        GridCell bCell = road.getB().getLocation();
        Point a = centerPoint(aCell);
        Point b = centerPoint(bCell);

        double dx = b.x - a.x;
        double dy = b.y - a.y;
        double len = Math.sqrt(dx * dx + dy * dy);
        double ux = dx / len;
        double uy = dy / len;

        // normal vector (perpendicular)
        double nx = -uy;
        double ny = ux;

        drawnLanes.clear();

        // Draw lanes A→B on the right side (index 0+)
        for (int i = 0; i < lanesAB.size(); i++) {
            Lane lane = lanesAB.get(i);
            double offset = (i + 0.5) * offsetStep;

            int sx = (int) (a.x + nx * offset);
            int sy = (int) (a.y + ny * offset);
            int ex = (int) (b.x + nx * offset);
            int ey = (int) (b.y + ny * offset);

            g.setColor(laneColors[i % laneColors.length]);
            g.drawLine(sx, sy, ex, ey);
            drawArrowHead(g, sx, sy, ex, ey);

            EditorLane el = new EditorLane();
            el.lane = lane;
            el.screenLine = new Line2D.Double(sx, sy, ex, ey);
            drawnLanes.add(el);
        }

        // Draw lanes B→A on the left side (index -1, -2...)
        for (int i = 0; i < lanesBA.size(); i++) {
            Lane lane = lanesBA.get(i);
            double offset = -(i + 0.5) * offsetStep;

            int sx = (int) (b.x + nx * offset);
            int sy = (int) (b.y + ny * offset);
            int ex = (int) (a.x + nx * offset);
            int ey = (int) (a.y + ny * offset);

            g.setColor(laneColors[i % laneColors.length]);
            g.drawLine(sx, sy, ex, ey);
            drawArrowHead(g, sx, sy, ex, ey);

            EditorLane el = new EditorLane();
            el.lane = lane;
            el.screenLine = new Line2D.Double(sx, sy, ex, ey);
            drawnLanes.add(el);
        }
    }

    private void drawArrowHead(Graphics2D g2, int x1, int y1, int x2, int y2) {
        final int size = (int) (6 * scale);

        double angle = Math.atan2(y2 - y1, x2 - x1);
        AffineTransform at = AffineTransform.getTranslateInstance(x2, y2);
        at.rotate(angle);

        Path2D arrowHead = new Path2D.Double();
        arrowHead.moveTo(0, 0);
        arrowHead.lineTo(-size, -size / 2.0);
        arrowHead.lineTo(-size, size / 2.0);
        arrowHead.closePath();

        g2.fill(at.createTransformedShape(arrowHead));
    }

    private Point centerPoint(GridCell cell) {
        return new Point(
                cell.getX() * cellSize() + cellSize() / 2,
                cell.getY() * cellSize() + cellSize() / 2);
    }

    @Override
    public Dimension getPreferredSize() {
        int w = (int) (cityMap.getWidth() * baseCellSize * scale);
        int h = (int) (cityMap.getHeight() * baseCellSize * scale);
        return new Dimension(w, h);
    }

    private void painteditview(Graphics2D g) {
        drawGrid(g);
        drawIntersections(g);
        drawRoads(g);
        drawConstructedLanes(g);
    }

    private void paintConstructedView(Graphics2D g) {
        int cs = cellSize();
        g.setColor(Color.DARK_GRAY);
        for (Intersection inter : cityMap.getIntersections()) {
            GridCell cell = inter.getLocation();
            int x = cell.getX() * cs;
            int y = cell.getY() * cs;
            g.fillRect(x, y, cs, cs);
        }
        g.setColor(Color.GRAY);

        for (Road road : cityMap.getRoads()) {
            boolean horizontal = road.getA().getY() == road.getB().getY();

            int total = Math.min(4, road.getLanesAtoB().size() + road.getLanesBtoA().size());
            double frac = total / 4.0;

            for (GridCell cell : road.getPathCells()) {
                int x0 = cell.getX() * cs;
                int y0 = cell.getY() * cs;

                int w, h, ox, oy;
                if (!horizontal) {
                    w = (int) Math.round(cs * frac);
                    h = cs;
                    ox = x0 + (cs - w) / 2;
                    oy = y0;
                } else {
                    w = cs;
                    h = (int) Math.round(cs * frac);
                    ox = x0;
                    oy = y0 + (cs - h) / 2;
                }

                g.fillRect(ox, oy, w, h);
            }
        }

        drawRoads(g);
    }

    private void drawTrafficLights(Graphics2D g) {
        for (Lane lane : cityMap.getLanes()) {
            Intersection to = lane.getTo();
            if (to == null || to.getTrafficLightManager() == null)
                continue;

            boolean green = to.getTrafficLightManager().isGreen(lane);

            // 找 lane 的起点坐标，往前偏移一点显示灯
            Point pFrom = centerPoint(lane.getFrom().getLocation());
            Point pTo = centerPoint(lane.getTo().getLocation());

            int r = (int) (6 * scale);
            int cx = (int) (pFrom.x + (pTo.x - pFrom.x) * 0.1);
            int cy = (int) (pFrom.y + (pTo.y - pFrom.y) * 0.1);

            g.setColor(green ? Color.GREEN : Color.RED);
            g.fillOval(cx - r, cy - r, 2 * r, 2 * r);
            g.setColor(Color.BLACK);
            g.drawOval(cx - r, cy - r, 2 * r, 2 * r);
        }
    }

}
