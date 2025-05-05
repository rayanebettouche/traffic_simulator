package view;

import controller.MapEditorController;
import controller.MapStructureBuilder;
import controller.VehicleController;
import controller.PathFinder;
import model.map.*;
import model.simulation.SimulationClock;
import model.vehicle.Vehicle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class MainFrame extends JFrame {

    private final CityMap cityMap;
    private final MapEditorController controller;
    private final MapPanel mapPanel;
    private final LaneInfoPanel infoPanel;

    private MapStructureBuilder builder;
    private SimulationClock clock;
    private VehicleController vehicleController;
    private PathFinder pathFinder;

    private Timer simulationTimer;

    public MainFrame() {
        setTitle("城市交通模拟器 - 地图编辑器");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cityMap = new CityMap(20, 20);
        controller = new MapEditorController(cityMap);
        mapPanel = new MapPanel(cityMap, controller);
        infoPanel = new LaneInfoPanel();

        createLoopMap();
        // 结构构建器
        builder = new MapStructureBuilder(cityMap);

        // link panel with lane info
        mapPanel.setLaneInfoPanel(infoPanel);

        JScrollPane scrollPane = new JScrollPane(mapPanel, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);

        // layout: left = map, right = info
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, mapPanel, infoPanel);
        split.setDividerLocation(1600);

        setLayout(new BorderLayout());
        add(split, BorderLayout.CENTER);
        add(createToolbar(), BorderLayout.NORTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel createToolbar() {
        JPanel panel = new JPanel(new BorderLayout());

        // 编辑工具组
        JPanel editPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton placeIntersectionBtn = new JButton("Place Intersection");
        JButton connectRoadBtn = new JButton("Connect Road");
        JButton editLaneBtn = new JButton("Edit Lane");

        JToggleButton editModeBtn = new JToggleButton("Edit Mode");
        editModeBtn.setSelected(true);
        editModeBtn.addItemListener(e -> {
            boolean isEditMode = editModeBtn.isSelected();
            mapPanel.setConstructedView(!isEditMode);
            mapPanel.repaint();

            if (isEditMode) {
                mapPanel.setVehicleController(null); // 不绘制车辆
                if (simulationTimer != null) {
                    simulationTimer.stop(); // 停止仿真
                }
            }
        });

        placeIntersectionBtn.addActionListener(e -> {
            controller.setMode(MapEditorController.Mode.PLACE_INTERSECTION);
            editModeBtn.setSelected(true); // 自动切回编辑模式
        });

        connectRoadBtn.addActionListener(e -> {
            controller.setMode(MapEditorController.Mode.CONNECT_ROAD);
            editModeBtn.setSelected(true);
        });

        editLaneBtn.addActionListener(e -> {
            controller.setMode(MapEditorController.Mode.EDIT_LANE);
            editModeBtn.setSelected(true);
        });

        editPanel.add(placeIntersectionBtn);
        editPanel.add(connectRoadBtn);
        editPanel.add(editLaneBtn);
        editPanel.add(editModeBtn);

        // 仿真控制组
        JPanel simPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton buildBtn = new JButton("Construct Map");
        JButton simulateBtn = new JButton("Start Simulation");

        buildBtn.addActionListener(e -> {
            builder.build();
            mapPanel.setConstructedView(true);
            System.out.println("Constructed map: " + cityMap.getIntersections().size() + " intersections, "
                    + cityMap.getLanes().size() + " lanes, " + cityMap.getRoads().size() + " roads.");
        });

        simulateBtn.addActionListener(this::startSimulation);

        simPanel.add(buildBtn);
        simPanel.add(simulateBtn);

        panel.add(editPanel, BorderLayout.WEST);
        panel.add(simPanel, BorderLayout.EAST);

        return panel;
    }

    private void startSimulation(ActionEvent e) {
        // 初始化仿真系统
        clock = new SimulationClock();
        vehicleController = new VehicleController(clock);
        pathFinder = new PathFinder();

        // 构造一辆车并设置路径（选用第一条和最后一条 Lane 测试）
        List<Lane> lanes = cityMap.getLanes();
        if (lanes.size() < 2) {
            System.out.println("Need at least two lanes to simulate.");
            return;
        }

        Lane start = lanes.get(0);
        Lane goal = lanes.get(lanes.size() - 1);
        List<Lane> path = pathFinder.findPath(start, goal);

        if (path.isEmpty()) {
            System.out.println("Invalid path: " + start + " to " + goal);
            return;
        }

        Vehicle vehicle = new Vehicle();
        vehicle.setPath(path);
        vehicleController.addVehicle(vehicle);

        // 启动定时器：每 100ms 更新仿真状态
        simulationTimer = new Timer(100, ev -> {
            clock.advanceTime();
            vehicleController.updateAll();
            mapPanel.repaint();
            for (Intersection i : cityMap.getIntersections()) {
                if (i.getTrafficLightManager() != null) {
                    i.getTrafficLightManager().update(clock.getCurrentTime());
                }
            }
        });
        simulationTimer.start();
        System.out.println("Simulation started.");

        // 通知面板可以绘制车辆
        mapPanel.setVehicleController(vehicleController);
    }

    private void createLoopMap() {
        // 四个路口
        Intersection A = new Intersection();
        Intersection B = new Intersection();
        Intersection C = new Intersection();
        Intersection D = new Intersection();

        cityMap.placeIntersection(5, 5, A);
        cityMap.placeIntersection(10, 5, B);
        cityMap.placeIntersection(10, 10, C);
        cityMap.placeIntersection(5, 10, D);

        // 四条道路（顺时针）
        Road AB = cityMap.buildRoadBetween(A, B);
        Road BC = cityMap.buildRoadBetween(B, C);
        Road CD = cityMap.buildRoadBetween(C, D);
        Road DA = cityMap.buildRoadBetween(D, A);

        // 每个方向设一条 Lane
        controller.setLaneCount(AB, B, A, 2);
        controller.setLaneCount(AB, A, B, 2);
        controller.setLaneCount(BC, B, C, 2);
        controller.setLaneCount(BC, C, B, 2);
        controller.setLaneCount(CD, C, D, 2);
        controller.setLaneCount(CD, D, C, 2);
        controller.setLaneCount(DA, D, A, 2);
        controller.setLaneCount(DA, A, D, 2);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}
