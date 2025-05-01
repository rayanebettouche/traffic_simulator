package view;

import controller.SimulationController;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame(SimulationController controller) {
        setTitle("Traffic Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);

        MapPanel mapPanel = new MapPanel(controller);
        add(mapPanel, BorderLayout.CENTER);

        setVisible(true);
    }
}