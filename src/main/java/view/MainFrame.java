package view;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.KeyStroke;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import controller.Audio;
import controller.SelectorEditor;

import model.*;

public class MainFrame {
    public static EscPanel sharedEscPanel;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }
        CityMap cityMap = new CityMap();
        SelectorEditor selectorEditor = new SelectorEditor(cityMap);
        SelectorEditor.setInstance(selectorEditor);
        Statistics statistics = new Statistics(cityMap);
        JFrame mainFrame = new JFrame();
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        sharedEscPanel = new EscPanel(cityMap);
        mainFrame.setSize(toolkit.getScreenSize());
        Audio.init();
        WelcomePanel welcomePanel = new WelcomePanel(); // Creates an instance of WelcomePanel
        mainFrame.setContentPane(welcomePanel); // Sets the WelcomePanel as the
                                                                                        // content pane
    
        mainFrame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "escdialog");
        mainFrame.getRootPane().getActionMap().put("escdialog", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e){

                JDialog escDialog = new JDialog(mainFrame, "setting", true);
                // pour continue sur la map
                escDialog.setModal(false);
                //System.out.println("Intersections at construction: " + cityMap.getIntersections().size());
                escDialog.setContentPane(sharedEscPanel);
                escDialog.pack();
                escDialog.setLocationRelativeTo(null);
                escDialog.setVisible(true);
            }
        });

        mainFrame.setVisible(true);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        /**
         * Adds a window listener to handle the closing event
         * Displays a confirmation dialog asking if the user wants to save the game before exiting
         */
        mainFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int choice = JOptionPane.showConfirmDialog(
                    mainFrame,
                    "Do you want to save your progress before exiting?",
                    "Exit Confirmation",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.WARNING_MESSAGE
                );
                if (choice == JOptionPane.YES_OPTION) {
                    sharedEscPanel.saveGame();
                    System.exit(0);
                } else if (choice == JOptionPane.NO_OPTION) {
                    System.exit(0);
                }
            }
        });

    }
}
