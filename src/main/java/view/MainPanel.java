package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Rectangle;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class MainPanel extends JPanel {
    StatisticsPanel statistics;
    MapPanel map;
    static double mapWidth;

    public MainPanel(StatisticsPanel statistics, MapPanel map) {
        this.statistics = statistics;
        this.map = map;
        map.setStatisticsPanel(statistics);
        statistics.setMapPanel(map);
        //System.out.println("Intersections at construction: " + map.getMap().getIntersections().size());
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
            // Crée un timer qui se déclenche toutes les 1000 ms (1 seconde)
            Timer trafficTimer = new Timer(1000, e -> {
                int vehicleCount = statistics.getStatistics().getTotalVehicles(); 
                statistics.getStatistics().trafficVehicleData(vehicleCount);
            });
            trafficTimer.start();
        });
    }

}
