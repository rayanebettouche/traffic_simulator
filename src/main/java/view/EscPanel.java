package view;

import javax.swing.*;
import javax.swing.border.Border;

import model.CityMap;
import model.Save;

import java.awt.*;
import java.awt.event.*;;

public class EscPanel extends JPanel{

    private CityMap cityMap;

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
        // button
        addButton("Resume", e -> resume());
        addButton("Save", e -> save());
        addButton("Setting", e -> mapEditor());
        addButton("Quit", e -> System.exit(0));

        
    }

    
    //same fonction like welcomePanel
    private void addButton(String text, ActionListener listener) {
        JButton button = new JButton(text); // Creates a button with the given text
        button.setAlignmentX(Component.CENTER_ALIGNMENT); // Centers the button horizontally
        button.setMaximumSize(new Dimension(200, 40)); // Sets the button's maximum size
        button.addActionListener(listener); // Associates the event listener
        button.setBackground(Color.CYAN);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 15));
        add(button); // Adds the button to the panel
        add(Box.createRigidArea(new Dimension(0, 50))); // Adds space between buttons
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

    private void mapEditor() {
        JFrame editorFrame = new JFrame("Map Editor");
        editorFrame.setSize(1225, 850);
        editorFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        editorFrame.add(new MapEditorPanel(cityMap));
        editorFrame.setVisible(true);
    }
}