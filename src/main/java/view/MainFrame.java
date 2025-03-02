package view;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.KeyStroke;
import javax.swing.UIManager;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import model.*;

public class MainFrame {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }
        //CityMap cityMap = CityMap.makeExample();
        Statistics statistics = new Statistics();
        JFrame mainFrame = new JFrame();
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        mainFrame.setSize(toolkit.getScreenSize());
        WelcomePanel welcomePanel = new WelcomePanel(); // Creates an instance of WelcomePanel
        mainFrame.setContentPane(new MainPanel(new StatisticsPanel(statistics), new MapPanel())); // Sets the WelcomePanel as the
                                                                                        // content pane
    
        mainFrame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "escdialog");
        mainFrame.getRootPane().getActionMap().put("escdialog", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e){

                JDialog escDialog = new JDialog(mainFrame, "setting", true);
                // pour continue sur la map
                escDialog.setModal(false);
                //creer le escpanel
                EscPanel escPanel = new EscPanel();
                escDialog.setContentPane(escPanel);
                escDialog.pack();
                escDialog.setLocationRelativeTo(null);
                escDialog.setVisible(true);
            }
        });

        mainFrame.setVisible(true);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}