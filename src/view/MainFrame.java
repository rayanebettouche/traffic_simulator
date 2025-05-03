package view;

import model.map.CityMap;
import controller.MapEditorController;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final CityMap cityMap;
    private final MapEditorController editorController;

    public MainFrame(CityMap cityMap, MapEditorController editorController) {
        this.cityMap = cityMap;
        this.editorController = editorController;

        setTitle("Editor mode");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        MapPanel mapPanel = new MapPanel(cityMap, editorController);
        ToolbarPanel toolbar = new ToolbarPanel(editorController);

        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(mapPanel), BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }
}
