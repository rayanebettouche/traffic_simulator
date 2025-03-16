package view;

import javax.swing.*;

import model.CityMap;
import model.Save;
import model.Statistics;

import java.awt.*;
import java.awt.event.*;

/**
 * Class representing the game's welcome panel
 * Contains options such as starting a new game, continuing, or quitting
 */
public class WelcomePanel extends JPanel {

    /**
     * Constructor for WelcomePanel
     * Initializes the graphical components and menu options
     */
    public WelcomePanel() {
        // Creates the main panel with vertical layout
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50)); // Adds padding around the panel

        // Game title
        JLabel titleLabel = new JLabel("Urban Traffic Management Simulator");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24)); // Sets font and size
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // Centers the title horizontally
        add(titleLabel); // Adds the title to the panel

        add(Box.createRigidArea(new Dimension(0, 100))); // Adds some space between the title and buttons

        // Adds the menu buttons

        addButton("Start New Game", e -> startNewGame()); // Start a new game
        addButton("Continue Game", e -> loadGame()); // Continue a saved game
        addButton("Quit", e -> System.exit(0)); // Quit the game
    }

    /**
     * Adds a button with an associated action to the panel
     *
     * @param text     Text displayed on the button
     * @param listener Action associated with the button
     */
    private void addButton(String text, ActionListener listener) {
        JButton button = new JButton(text); // Creates a button with the given text
        button.setAlignmentX(Component.CENTER_ALIGNMENT); // Centers the button horizontally
        button.setMaximumSize(new Dimension(200, 40)); // Sets the button's maximum size
        button.addActionListener(listener); // Associates the event listener
        button.setBackground(Color.CYAN);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 15));
        add(button); // Adds the button to the panel
        add(Box.createRigidArea(new Dimension(0, 100))); // Adds space between buttons
    }

    /**
     * Starts a new game
     */
    private void startNewGame() {
        System.out.println("Start New Game");

        Statistics statistics = new Statistics();

        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (topFrame != null) {
            topFrame.setContentPane(new MainPanel(new StatisticsPanel(statistics), new MapPanel()));
            topFrame.revalidate();
            topFrame.repaint();
        }
    }

    /**
     * Loads a saved game
     */
    private void loadGame() {
        System.out.println("Load Game");
        /**CityMap loadedMap = Save.load();
        Statistics statistics = new Statistics();
        if (loadedMap != null) {
            System.out.println("Game loaded successfully");
            JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (topFrame != null) {
                topFrame.setContentPane(new MainPanel(new StatisticsPanel(statistics), new MapPanel()));
                topFrame.revalidate();
                topFrame.repaint();
            }
        } else {
            JOptionPane.showMessageDialog(this, "No saved game found", "Load Error", JOptionPane.ERROR_MESSAGE);
        }*/
    }
}