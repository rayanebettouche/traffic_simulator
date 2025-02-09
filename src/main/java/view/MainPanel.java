package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

public class MainPanel extends JPanel {
    StatisticsPanel statistics;
    MapPanel map;
    static double mapWidth;

    public MainPanel(StatisticsPanel statics, MapPanel map) {
        SwingUtilities.invokeLater(() -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            mapWidth = window.getSize().getWidth();
            setBounds(new Rectangle(window.getSize()));
            setLayout(new BorderLayout());
            JScrollPane mapScrole = new JScrollPane(map);
            JScrollPane stateScrole = new JScrollPane(statics);

            add(mapScrole, BorderLayout.CENTER);
            add(stateScrole, BorderLayout.EAST);
            map.setBorder(BorderFactory.createLineBorder(Color.GREEN));
            setBorder(BorderFactory.createLineBorder(Color.RED));
            statics.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        });
    }

}
