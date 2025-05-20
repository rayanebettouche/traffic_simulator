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

import model.*;


/**
 * The {@code MainFrame} class serves as the game entry point
 * <p>
 * It initializes the UI components, configures the main window, sets up
 * keyboard shortcuts, and handles the game shutdown process,
 * including prompting the user to save the game state
 * </p>
 */
public class MainFrame {

    /**
     * A instance of the {@link EscPanel}, used to display
     * settings or pause options when the Escape key is pressed
     */
    public static EscPanel sharedEscPanel;

    /**
     * The game's main method.
     * <p>
     * This method sets the UI look and feel, creates the main frame,
     * initializes the game map, statistics, audio, and displays the {@link WelcomePanel}
     * It also registers an Escape key binding to open the settings dialog and adds a window closing confirmation dialog
     * </p>
     *
     * @param args command-line arguments
     */

    public static void main(String[] args) {

        // Set the Nimbus Look and Feel
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Initialize game data
        CityMap cityMap = new CityMap();
        Statistics statistics = new Statistics(cityMap);

        // Create the main game window
        JFrame mainFrame = new JFrame();
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        sharedEscPanel = new EscPanel(cityMap);
        mainFrame.setSize(toolkit.getScreenSize());

        // Initialize audio system
        Audio.init();

        // Load and display the welcome panel
        WelcomePanel welcomePanel = new WelcomePanel(); // Creates an instance of WelcomePanel
        mainFrame.setContentPane(welcomePanel); // Sets the WelcomePanel as the content pane
    
        // Bind Escape key to open the settings dialog
        mainFrame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "escdialog");
        mainFrame.getRootPane().getActionMap().put("escdialog", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e){

                // Open a dialog with the settings panel (EscPanel)
                JDialog escDialog = new JDialog(mainFrame, "setting", true);
                // pour continue sur la map
                escDialog.setModal(false);
                escDialog.setContentPane(sharedEscPanel);
                escDialog.pack();
                escDialog.setLocationRelativeTo(null);
                escDialog.setVisible(true);
            }
        });

        // Display the main window
        mainFrame.setVisible(true);

        // Exit the game
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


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
