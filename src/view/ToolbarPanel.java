package view;

import controller.MapEditorController;

import javax.swing.*;
import java.awt.*;

public class ToolbarPanel extends JPanel {

    public ToolbarPanel(MapEditorController controller) {
        setLayout(new FlowLayout());

        JButton btnPlace = new JButton("place intersection");
        JButton btnConnect = new JButton("connect road between intersections");

        btnPlace.addActionListener(e -> controller.setMode(MapEditorController.Mode.PLACE_INTERSECTION));
        btnConnect.addActionListener(e -> controller.setMode(MapEditorController.Mode.CONNECT_ROAD));

        add(btnPlace);
        add(btnConnect);
    }
}
