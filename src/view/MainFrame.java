package view;

import controller.MapEditorController;
import model.map.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {

    private final CityMap cityMap;
    private final MapEditorController controller;
    private final MapPanel mapPanel;

    public MainFrame() {
        setTitle("城市交通模拟器 - 地图编辑器");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cityMap = new CityMap(20, 20);
        controller = new MapEditorController(cityMap);
        mapPanel = new MapPanel(cityMap, controller);

        setLayout(new BorderLayout());
        add(mapPanel, BorderLayout.CENTER);
        add(createToolbar(), BorderLayout.NORTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel createToolbar() {
        JPanel panel = new JPanel();

        JButton placeIntersectionBtn = new JButton("添加路口");
        JButton connectRoadBtn = new JButton("连接道路");
        JButton addLaneBtn = new JButton("添加车道");

        placeIntersectionBtn.addActionListener(e -> controller.setMode(MapEditorController.Mode.PLACE_INTERSECTION));
        connectRoadBtn.addActionListener(e -> controller.setMode(MapEditorController.Mode.CONNECT_ROAD));
        addLaneBtn.addActionListener(e -> controller.setMode(MapEditorController.Mode.EDIT_LANE));

        panel.add(placeIntersectionBtn);
        panel.add(connectRoadBtn);
        panel.add(addLaneBtn);

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}
