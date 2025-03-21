package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

public class MainPanel extends JPanel {
    StatisticsPanel statistics;
    MapPanel map;
    static double mapWidth;

    public MainPanel(StatisticsPanel statistics, MapPanel map) {
        this.statistics = statistics;
        SwingUtilities.invokeLater(() -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            setBounds(new Rectangle(window.getSize()));
            setLayout(new BorderLayout());
            JScrollPane mapscroll=new JScrollPane(map);
            add(mapscroll, BorderLayout.CENTER);
            add(statistics.getScrollPane(), BorderLayout.EAST);
            map.setBorder(BorderFactory.createLineBorder(Color.GREEN));
            setBorder(BorderFactory.createLineBorder(Color.RED));
            statistics.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        });
    }

}
