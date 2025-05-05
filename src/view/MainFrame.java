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
        JPanel panel = new JPanel();

        JButton placeIntersectionBtn = new JButton("add intersection");
        JButton connectRoadBtn = new JButton("connect road");
        JButton editLaneBtn = new JButton("edit lane");
        JButton buildBtn = new JButton("construct map");
        JButton simulateBtn = new JButton("Start Simulation");

        JToggleButton editModeBtn = new JToggleButton("Edit Mode");
        editModeBtn.setSelected(true); // 默认是编辑模式

        editModeBtn.addItemListener(e -> {
            boolean isEditMode = editModeBtn.isSelected();
            mapPanel.setConstructedView(!isEditMode); // 编辑模式 = 不展示构建视图
            mapPanel.repaint();

            // 若切回编辑模式，可清除车辆控制器（避免车残留）
            if (isEditMode) {
                mapPanel.setVehicleController(null); // 车辆不再绘制
                if (simulationTimer != null) {
                    simulationTimer.stop(); // 停止仿真
                }
            }
        });
        panel.add(editModeBtn);

        placeIntersectionBtn.addActionListener(e -> {
            controller.setMode(MapEditorController.Mode.PLACE_INTERSECTION);
            mapPanel.setConstructedView(false);
        });
        connectRoadBtn.addActionListener(e -> controller.setMode(MapEditorController.Mode.CONNECT_ROAD));
        editLaneBtn.addActionListener(e -> controller.setMode(MapEditorController.Mode.EDIT_LANE));
        buildBtn.addActionListener(e -> {
            builder.build();
            mapPanel.setConstructedView(true);
            System.out.println("结构构建完成");
        });
        simulateBtn.addActionListener(this::startSimulation);

        panel.add(placeIntersectionBtn);
        panel.add(connectRoadBtn);
        panel.add(editLaneBtn);
        panel.add(buildBtn);
        panel.add(simulateBtn);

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
            System.out.println("需要至少两条车道进行仿真");
            return;
        }

        Lane start = lanes.get(0);
        Lane goal = lanes.get(lanes.size() - 1);
        List<Lane> path = pathFinder.findPath(start, goal);

        if (path.isEmpty()) {
            System.out.println("路径规划失败");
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
        });
        simulationTimer.start();
        System.out.println("仿真开始");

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
        controller.setLaneCount(AB, A, B, 1);
        controller.setLaneCount(BC, B, C, 1);
        controller.setLaneCount(CD, C, D, 1);
        controller.setLaneCount(DA, D, A, 1);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}
