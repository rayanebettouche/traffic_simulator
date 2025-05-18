package view;

import javax.swing.*;

import model.CityMap;
import model.Save;
import model.Statistics;
import model.Vehicules.Vehicles;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;

import controller.Audio;

/**
 * Class representing the game's welcome panel
 * Contains options such as starting a new game, continuing, or quitting
 */
public class WelcomePanel extends JPanel {

    private Image backgroundImage;
    private CityMap map;
    private MapPanel mapPanel;

    /**
     * Constructor for WelcomePanel
     * Initializes the graphical components and menu options
     */
    public WelcomePanel() {
        // Background
        backgroundImage = new ImageIcon("src/main/resources/welcomeBackground.png").getImage();

        // Creates the main panel with vertical layout
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50)); // Adds padding around the panel

        // Game title
        JLabel titleLabel = new JLabel("Urban Traffic Management Simulator");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24)); // Sets font and size
        titleLabel.setForeground(Color.ORANGE); // Color
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // Centers the title horizontally
        add(titleLabel); // Adds the title to the panel

        add(Box.createRigidArea(new Dimension(0, 100))); // Adds some space between the title and buttons

        // Adds the menu buttons

        addButton("Start New Game", e -> startNewGame()); // Start a new game
        addButton("Continue Game", e -> loadGame()); // Continue a saved game
        addButton("Quit", e -> System.exit(0)); // Quit the game
        addButton("Personnalise Map", e -> personalise_a_map()); // To create a personnalised map
        addButton("Load Personnalised Map", e -> loadPersonnalisedMap()); // To load a personnalised map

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
        //button.addActionListener(listener); // Associates the event listener
        button.setBackground(Color.BLUE);
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(new Color(0, 80, 180));
            }

            public void mouseExited(MouseEvent evt) {
                button.setBackground(Color.BLUE);
            }
        });

        button.addActionListener(e -> {
            Audio.playClickSound();
            listener.actionPerformed(e); // Exécute l'action réelle du bouton
        });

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

        map = new CityMap();
        Statistics statistics = new Statistics(map);
        MapPanel mapPanel = new MapPanel();

        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (topFrame != null) {
            topFrame.setContentPane(new MainPanel(new StatisticsPanel(statistics), mapPanel));
            //System.out.println("Intersections at construction: " + mapPanel.getMap().getIntersections().size());
            topFrame.revalidate();
            topFrame.repaint();
        }
    }

    /**
     * Loads a saved game
     */
    private void loadGame() {
        System.out.println("Load Game");
        mapPanel = new MapPanel();
        CityMap loadedMap = Save.load();
        mapPanel.setMap(loadedMap);
        Statistics statistics = new Statistics(loadedMap);
        if (loadedMap != null) {
            loadedMap.rebuildAfterLoad();
            System.out.println("Game loaded successfully");
            System.out.println("Loaded intersections: " + (loadedMap != null ? loadedMap.getIntersections().size() : "—"));
            JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (topFrame != null) {
                topFrame.setContentPane(new MainPanel(new StatisticsPanel(statistics), mapPanel));
                topFrame.revalidate();
                topFrame.repaint();
                mapPanel.add_labels();
                mapPanel.drawMap();
                mapPanel.loop();
                mapPanel.revalidate();
                mapPanel.repaint();
            }
            loadedMap.launch_city();
        } else {
            JOptionPane.showMessageDialog(this, "No saved game found", "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void personalise_a_map() {
        File file = new File("personnalisedMap.txt");
        CityMap loadedMap;
        try {
            loadedMap = model.CityMapLoader.loadFromFile(file);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                this,
                "Erreur lors du chargement de la carte :\n" + e.getMessage(),
            "Load Error",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        if (loadedMap == null) {
            JOptionPane.showMessageDialog(
                this,
            "Aucune carte personnalisée trouvée (personnalisedMap.txt introuvable ou invalide).",
            "Load Error",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (topFrame != null) {
            topFrame.setContentPane(new MapEditor(loadedMap));
            topFrame.revalidate();
            topFrame.repaint();
        }
    }

    /**
     * Paints the background image
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
    }

    public void setmap(CityMap map){
        this.map = map;
    }

   private void loadPersonnalisedMap() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                CityMap loadedMap = model.CityMapLoader.loadFromFile(file);
                if (loadedMap == null) {
                    JOptionPane.showMessageDialog(this, "null or unvalid map", "error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                System.out.println("successfully loaded map");
                System.out.println("intersections : " + loadedMap.getIntersections().size());
                System.out.println("roads : " + loadedMap.getRoads().size());
                System.out.println("vehicles : " + loadedMap.getVehicles().size());

                Statistics statistics = new Statistics(loadedMap);
                MapPanel mapPanel = new MapPanel();
                mapPanel.setMap(loadedMap);

                JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                if (topFrame != null) {
                    topFrame.setContentPane(new MainPanel(new StatisticsPanel(statistics), mapPanel));
                    topFrame.revalidate();
                    topFrame.repaint();
                }
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "error loading map", "error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}