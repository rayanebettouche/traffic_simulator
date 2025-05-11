package view;

import javax.swing.*;
import model.CityMap;
import model.Save;
import controller.Audio;
import model.Autosave;
import java.awt.*;
import java.awt.event.*;

/**
 * EscPanel provides a settings interface during the game pause
 * It allows users to resume, save, adjust audio, change theme, or quit
 */
public class EscPanel extends JPanel {

    private CityMap cityMap;
    private Audio audio;
    private String selectedTheme;

    private JButton resumeButton, saveButton, settingsButton, audioButton, quitButton, backButton, themeButton;
    private JPanel audioPanel, themePanel;
    private JComboBox<String> themeSelector;
    private JCheckBox autosaveCheckbox;

    /**
     * Constructs the EscPanel with all UI elements initialized
     *
     * @param cityMap the current map of the game, used for saving
     */
    public EscPanel(CityMap cityMap) {
        this.cityMap = cityMap;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        addTitle("Setting");
        add(Box.createRigidArea(new Dimension(0, 50)));

        initializeButtons();
        initializeAudioPanel();
        initializeThemePanel();

        add(audioPanel);
        add(themePanel);
    }

    /**
     * Adds the main title label to the panel
     *
     * @param text the title text
     */
    private void addTitle(String text) {
        JLabel titleLabel = new JLabel(text);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(titleLabel);
    }

    /**
     * Initializes and adds all control buttons
     */
    private void initializeButtons() {
        resumeButton = createButton("Resume", e -> resumeGame());
        saveButton = createButton("Save", e -> saveGame());
        settingsButton = createButton("Setting", e -> toggleSettings());
        quitButton = createButton("Quit", e -> System.exit(0));
        audioButton = createButton("Audio", e -> togglePanel(audioPanel));
        themeButton = createButton("Theme", e -> togglePanel(themePanel));
        backButton = createButton("Back", e -> toggleSettings());

        autosaveCheckbox = new JCheckBox("Autosave", false); 

        autosaveCheckbox.addActionListener(e -> {
            boolean isEnabled = autosaveCheckbox.isSelected();
            if (isEnabled) {
                Autosave.startAutoSave(cityMap);
                System.out.println("Autosave enabled");
            } else {
                Autosave.stopAutoSave();
                System.out.println("Autosave disabled");
            }
        });

        add(autosaveCheckbox);

        audioButton.setVisible(false);
        themeButton.setVisible(false);
        backButton.setVisible(false);
    }

    /**
     * Creates a styled button with an attached action listener
     *
     * @param text     the button label
     * @param action   the action to perform on click
     * @return the created JButton
     */
    private JButton createButton(String text, ActionListener action) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 40));
        button.setBackground(Color.CYAN);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.addActionListener(action);
        add(button);
        add(Box.createRigidArea(new Dimension(0, 50)));
        return button;
    }

    /**
     * Initializes the audio settings panel including mute and volume controls
     */
    private void initializeAudioPanel() {
        audioPanel = new JPanel();
        audioPanel.setLayout(new BoxLayout(audioPanel, BoxLayout.Y_AXIS));
        audioPanel.setVisible(false);

        JCheckBox muteCheckbox = new JCheckBox("Mute", true);
        muteCheckbox.addActionListener(e -> {
            if (muteCheckbox.isSelected()) {
                Audio.stopTrafficAudio();
                System.out.println("Muted");
            } else {
                Audio.playTrafficAudio();
                Audio.loopTrafficAudio();
                System.out.println("Unmuted");
            }
        });

        JSlider volumeSlider = new JSlider(0, 100, 100);  // Volume range from 0 to 100
        volumeSlider.addChangeListener(e -> {
        int volume = volumeSlider.getValue();  // Get the current value of the slider
        Audio.setVolume(Audio.getTrafficAudio(), volume / 100.0f);  // Set the volume for trafficAudio
        System.out.println("Volume: " + volume);
    });

        audioPanel.add(muteCheckbox);
        audioPanel.add(volumeSlider);
    }

    /**
     * Initializes the theme selector panel
     */
    private void initializeThemePanel() {
        themePanel = new JPanel();
        themePanel.setLayout(new BoxLayout(themePanel, BoxLayout.Y_AXIS));
        themePanel.setVisible(false);

        String[] themes = {"Nimbus", "Metal", "Motif"};
        themeSelector = new JComboBox<>(themes);
        themeSelector.setSelectedItem(selectedTheme);

        themeSelector.addActionListener(e -> {
            selectedTheme = (String) themeSelector.getSelectedItem();
            try {
                switch (selectedTheme) {
                    case "Nimbus" -> UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
                    case "Metal" -> UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
                    case "Motif" -> UIManager.setLookAndFeel("com.sun.java.swing.plaf.motif.MotifLookAndFeel");
                }
                SwingUtilities.updateComponentTreeUI(SwingUtilities.getWindowAncestor(this));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        themePanel.add(themeSelector);
    }

    /**
     * Resumes the game by closing the current window
     */
    private void resumeGame() {
        System.out.println("continue");
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
        }
        Audio.playClickSound();
    }

    /**
     * Saves the current game state and displays a confirmation message
     */
    private void saveGame() {
        if (cityMap != null) {
            cityMap.prepareForSave();
            Save.save(cityMap);
            //System.out.println("Saving intersections: " + cityMap.getIntersections().size() + " items");
            showTemporaryMessage("Game saved", 2000);
        } else {
            System.out.println("Save error: cityMap is null");
        }
        Audio.playClickSound();
    }

    /**
     * Displays a temporary confirmation message in the panel
     *
     * @param message  the message to display
     * @param duration the display duration in milliseconds
     */
    private void showTemporaryMessage(String message, int duration) {
        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(new Font("Arial", Font.BOLD, 10));
        messageLabel.setForeground(Color.RED);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(messageLabel);
        revalidate();
        repaint();

        new Timer(duration, e -> {
            remove(messageLabel);
            revalidate();
            repaint();
        }).start();
    }

    /**
     * Toggles the visibility of the main buttons and the settings options
     */
    private void toggleSettings() {
        toggleVisibility(resumeButton, saveButton, settingsButton, quitButton, audioButton, themeButton, backButton);
        audioPanel.setVisible(false);
        themePanel.setVisible(false);
        autosaveCheckbox.setVisible(false);
        Audio.playClickSound();
    }

    /**
     * Shows or hides the specified panel (audio or theme)
     *
     * @param panel the panel to toggle
     */
    private void togglePanel(JPanel panel) {
        boolean isVisible = panel.isVisible();
        audioPanel.setVisible(false);
        themePanel.setVisible(false);
        panel.setVisible(!isVisible);
        if (panel == themePanel) {
            themeSelector.setSelectedItem(selectedTheme);
        }
        revalidate();
        repaint();
        Audio.playClickSound();
    }

    /**
     * Toggles visibility for multiple UI components
     *
     * @param components the components to toggle
     */
    private void toggleVisibility(JComponent... components) {
        for (JComponent c : components) {
            c.setVisible(!c.isVisible());
        }
        revalidate();
        repaint();
        Audio.playClickSound();
    }

    public void setMap(CityMap map){
        this.cityMap = map;
    }
}
