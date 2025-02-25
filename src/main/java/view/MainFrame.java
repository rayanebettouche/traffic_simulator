package view;

import javax.swing.JFrame;
import javax.swing.UIManager;

import java.awt.*;
import model.*;

public class MainFrame {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }
        CityMap cityMap = new CityMap();
        JFrame mainFrame = new JFrame();
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        mainFrame.setSize(toolkit.getScreenSize());
        WelcomePanel welcomePanel = new WelcomePanel(); // Creates an instance of WelcomePanel
        mainFrame.setContentPane(new MainPanel(new StatisticsPanel(), new MapPanel(cityMap))); // Sets the WelcomePanel
                                             
                                                                                               // as the
        // content pane
        mainFrame.setVisible(true);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}