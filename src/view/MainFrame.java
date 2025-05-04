package view;

import controller.MapEditorController;
import controller.MapStructureBuilder;
import model.map.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {

    private final CityMap cityMap;
    private final MapEditorController controller;
    private final MapPanel mapPanel;
    private final LaneInfoPanel infoPanel;

    public MainFrame() {
        setTitle("城市交通模拟器 - 地图编辑器");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cityMap = new CityMap(20, 20);
        controller = new MapEditorController(cityMap);
        mapPanel = new MapPanel(cityMap, controller);
        infoPanel = new LaneInfoPanel();

        // link panel with lane info
        mapPanel.setLaneInfoPanel(infoPanel);

        JScrollPane scrollPane = new JScrollPane(mapPanel,JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);

        // layout: left = map, right = info
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollPane, infoPanel);
        split.setDividerLocation(1600); // adjust based on your screen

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
        JButton EditLanebtn = new JButton("edit lane");

        JToggleButton editorToggle = new JToggleButton("Editor");
        editorToggle.addItemListener(e -> {
        boolean constructed = editorToggle.isSelected();
        mapPanel.setConstructedView(constructed);
        if (constructed) {
            new MapStructureBuilder(cityMap).build();
        }
    });
    panel.add(editorToggle);

        placeIntersectionBtn.addActionListener(e -> controller.setMode(MapEditorController.Mode.PLACE_INTERSECTION));
        connectRoadBtn.addActionListener(e -> controller.setMode(MapEditorController.Mode.CONNECT_ROAD));
        EditLanebtn.addActionListener(e -> controller.setMode(MapEditorController.Mode.EDIT_LANE));

        panel.add(placeIntersectionBtn);
        panel.add(connectRoadBtn);
        panel.add(EditLanebtn);

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}
