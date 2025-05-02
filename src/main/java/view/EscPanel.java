package view;

import javax.swing.*;
import javax.swing.border.Border;

import controller.Audio;
import model.CityMap;
import model.Save;

import java.awt.*;
import java.awt.event.*;;

public class EscPanel extends JPanel{

    private CityMap cityMap;
    private JButton resumeButton;
    private JButton saveButton;
    private JButton settingsButton;
    private JButton audioButton;
    private JButton quitButton;
    private JButton backButton;
    private JButton themeButton;
    private JPanel themePanel;
    private JPanel audioPanel;
    private Audio audio;
    private String selectedTheme;
    private JComboBox<String> themeSelector;


    public EscPanel(CityMap cityMap){
        this.cityMap = cityMap;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        setBorder(BorderFactory.createEmptyBorder(50,50,50,50));

        //Titre
        JLabel titleLabel = new JLabel("Setting");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(titleLabel);
        // between titre and button
        add(Box.createRigidArea(new Dimension(0, 50)));

        // buttons
        resumeButton = addButton("Resume", e -> resume());
        saveButton = addButton("Save", e -> save());
        settingsButton = addButton("Setting", e -> settings());
        quitButton = addButton("Quit", e -> System.exit(0));
        audioButton = addButton("Audio", e -> toggleAudioOptions());
        audioButton.setVisible(false);
        themeButton = addButton("Theme", e -> toggleThemeOptions());
        themeButton.setVisible(false);
        
        backButton = addButton("Back", e -> settings());
        backButton.setVisible(false);
        audio = new Audio("");


        // audio panel
        audioPanel = new JPanel();
        audioPanel.setLayout(new BoxLayout(audioPanel, BoxLayout.Y_AXIS));
        audioPanel.setVisible(false);

        // theme panel
        themePanel = new JPanel();
        themePanel.setLayout(new BoxLayout(themePanel, BoxLayout.Y_AXIS));
        themePanel.setVisible(false);

        JCheckBox muteCheckbox = new JCheckBox("Mute", true);
        JSlider volumeSlider = new JSlider(0, 100, 100);

        // Mute checkbox action
        muteCheckbox.addActionListener(e -> {
            boolean muted = muteCheckbox.isSelected();
            if (muted){
                audio.stop();
                System.out.println("muted");
            }
            else {
                audio.play(true);
                System.out.println("unmuted");
            }
        });

        // Volume slider action
        volumeSlider.addChangeListener(e -> {
            int value = volumeSlider.getValue();
            audio.setVolume(value);
            System.out.println("Volume : " + value);
        });

        String[] themes = {"Nimbus", "Metal", "Motif"};
        themeSelector = new JComboBox<>(themes);
        themeSelector.setSelectedItem(selectedTheme); 


        // Action when a theme is selected
        themeSelector.addActionListener(e -> {
        selectedTheme = (String) themeSelector.getSelectedItem();
        try {
            switch (selectedTheme) {
                case "Nimbus":
                    UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
                    break;
                case "Metal":
                    UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
                    break;
                case "Motif":
                    UIManager.setLookAndFeel("com.sun.java.swing.plaf.motif.MotifLookAndFeel");
                    break;
            }
            SwingUtilities.updateComponentTreeUI(SwingUtilities.getWindowAncestor(this));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    });

        audioPanel.add(muteCheckbox);
        audioPanel.add(volumeSlider);
        themePanel.add(themeSelector);

        add(audioPanel);
        add(themePanel);

        
    }

    
    //same fonction like welcomePanel
    private JButton addButton(String text, ActionListener listener) {
        JButton button = new JButton(text); // Creates a button with the given text
        button.setAlignmentX(Component.CENTER_ALIGNMENT); // Centers the button horizontally
        button.setMaximumSize(new Dimension(200, 40)); // Sets the button's maximum size
        button.addActionListener(listener); // Associates the event listener
        button.setBackground(Color.CYAN);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 15));
        add(button); // Adds the button to the panel
        add(Box.createRigidArea(new Dimension(0, 50))); // Adds space between buttons
        return button;
    }

    //continue the game
    private void resume(){
        System.out.println("continue");

        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
        window.dispose();  // close the window and continue the game
    }
    }

    /**
     * Saves the current state of the game and show a message if the game is saved
    */
    private void save(){
        if (cityMap != null) {
            Save.save(cityMap);
            showSaveMessage("Game saved", 2000);
        } else {
            System.out.println("error");
        }
    }

    /**
     * Displays a temporary message on the panel to confirm the save
     * 
     * @param message  message to display
     * @param duration time display of the message
     */
    private void showSaveMessage(String message, int duration) {
        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(new Font("Arial", Font.BOLD, 10));
        messageLabel.setForeground(Color.RED);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(messageLabel);
        revalidate();
        repaint();
    
        // Ensure the message is displayed before starting the timer
        new Timer(duration, e -> {
            remove(messageLabel);
            revalidate();
            repaint();
        }).start();
    }

    /**
     * Toggles visibility of the main buttons and settings options
     */
    private void settings() {
        resumeButton.setVisible(!resumeButton.isVisible());
        saveButton.setVisible(!saveButton.isVisible());
        settingsButton.setVisible(!settingsButton.isVisible());
        audioButton.setVisible(!audioButton.isVisible());
        themeButton.setVisible(!themeButton.isVisible());
        backButton.setVisible(!backButton.isVisible());
        quitButton.setVisible(!quitButton.isVisible());
        if (audioPanel.isVisible()){
            audioPanel.setVisible(false);
        }
        if (themePanel.isVisible()){
            themePanel.setVisible(false);
        }
        revalidate();
        repaint();
    }
    


    /**
     * Toggles the visibility of the audio settings panel
     */
    private void toggleAudioOptions() {
        audioPanel.setVisible(!audioPanel.isVisible());
        if (themePanel.isVisible()){
            themePanel.setVisible(false);
        }
        revalidate();
        repaint();
    }

    /**
     * Toggles the visibility of the theme settings panel
     */
    private void toggleThemeOptions(){
        themePanel.setVisible(!themePanel.isVisible());
        if (themePanel.isVisible()) {
            themeSelector.setSelectedItem(selectedTheme);
        }
        if (audioPanel.isVisible()){
            audioPanel.setVisible(false);
        }
        revalidate();
        repaint();
    }
}