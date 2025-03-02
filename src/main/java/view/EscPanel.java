package view;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.*;;

public class EscPanel extends JPanel{

    public EscPanel(){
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
        addButton("Setting", null);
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
        add(Box.createRigidArea(new Dimension(0, 100))); // Adds space between buttons
    }

    //continue the game
    private void resume(){
        System.out.println("continue");

        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
        window.dispose();  // close the window and continue the game
    }
    }

    private void save(){
        System.out.println("save");
    }
}