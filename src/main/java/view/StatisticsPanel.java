package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.BorderLayout;
import java.awt.Font;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import model.CityMap;
import model.Statistics;
import controller.SelectorEditor;
import controller.Selector.SELECTABLE;

/**
 * Class for the statistics view of the traffic
 */
class StatisticsPanel extends JPanel {

    private Statistics statistics;
    private SelectorEditor selectorEditor;
    private CityMap citymap;
    private JScrollPane scrollPane;
    private JLabel averageDistanceLabel = createStyledLabel();
    private JLabel averageTravelTimeLabel = createStyledLabel();
    private JLabel fuelConsumptionLabel = createStyledLabel();
    private JLabel averageSpeedLabel = createStyledLabel();
    private JLabel averageWaitLabel = createStyledLabel();
    private JLabel trafficJamLabel = createStyledLabel();
    private JLabel roadTraversalTimeLabel = createStyledLabel();
    private JButton addRoadButton = createButton("Add Road", e -> addRoad());
    private JButton removeButton = createButton("Remove", e -> remove());
    private JButton addBuildingButton = createButton("Add Building", e -> addBuilding());
    private JButton deselectButton = createButton("Deselect", e -> selectorEditor.deselect());
    private JButton saveMapButton = createButton("Save Map", e -> saveMap());

    /**
     * StatisticsPanel constructor with traffic statistics and a city map
     *
     * @param statistics traffic statistics to be displayed
     * @param citymap city map associated with the statistics
     */
    public StatisticsPanel(Statistics statistics, CityMap citymap) {
        this.statistics = statistics;
        this.citymap = citymap;
        this.selectorEditor = SelectorEditor.getInstance();

        setBackground(new Color(45, 59, 80));
        setLayout(new BorderLayout());

        add(createTitleLabel(), BorderLayout.NORTH);
        add(createStatsPanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        addRoadButton.setVisible(false);
        removeButton.setVisible(false);
        addBuildingButton.setVisible(false);
        deselectButton.setVisible(false);
        saveMapButton.setVisible(false);

        updateStatistics();
    }

    /**
     * Creates and returns a title label for the statistics panel
     *
     * @return JLabel representing the title
     */
    private JLabel createTitleLabel() {
        JLabel title = new JLabel("Statistics", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 40));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(10, 20, 20, 10));
        return title;
    }

    /**
     * Creates and returns a panel containing traffic statistics
     *
     * @return JPanel containing statistics labels
     */
    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setBorder(new EmptyBorder(10, 20, 20, 10));
        statsPanel.setBackground(new Color(52, 73, 95));

        for (JLabel label : List.of(averageDistanceLabel, averageTravelTimeLabel, fuelConsumptionLabel,
                averageSpeedLabel, averageWaitLabel, trafficJamLabel, roadTraversalTimeLabel)) {
            statsPanel.add(label);
        }

        for (JButton button : List.of(addRoadButton, removeButton, addBuildingButton, deselectButton, saveMapButton)) {
            statsPanel.add(button);
        }
        return statsPanel;
    }

    /**
     * Creates and returns a panel containing buttons
     *
     * @return JPanel containing buttons
     */
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(new EmptyBorder(20, 15, 20, 0));
        buttonPanel.setBackground(new Color(45, 59, 80));

        JButton editButton = createButton("Map Edit", e -> toggleEditMode());
        JButton menuButton = createButton("Menu", e -> returnToMenu());

        buttonPanel.add(editButton);
        buttonPanel.add(menuButton);
        return buttonPanel;
    }


    /**
     * Creates a stylised JButton with an action listener
     *
     * @param text text to display on the button
     * @param action action when the button is clicked
     * @return styled JButton with the specified text and action
     */
    private JButton createButton(String text, java.awt.event.ActionListener action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setPreferredSize(new Dimension(175, 40));
        button.setMaximumSize(new Dimension(175, 40));
        button.setBackground(Color.YELLOW);
        button.setForeground(Color.BLACK);
        button.addActionListener(action);
        return button;
    }

    /**
     * Creates a styled JLabel for displaying statistics
     *
     * @return a formatted JLabel instance
     */
    private JLabel createStyledLabel() {
        JLabel label = new JLabel();
        label.setFont(new Font("Arial", Font.PLAIN, 15));
        label.setForeground(Color.WHITE);
        label.setBorder(new EmptyBorder(10, 0, 10, 0));
        return label;
    }


    /**
     * Updates the statistics labels with the latest values from the statistics
     * It refreshes the displayed values for all statistics
     */
    public void updateStatistics() {
        averageDistanceLabel.setText("Average Distance: " + statistics.getAverageTravelDistance());
        averageTravelTimeLabel.setText("Average Travel Time: " + statistics.getAverageTravelTime());
        fuelConsumptionLabel.setText("Fuel Consumption: " + statistics.getAverageFuelConsumption());
        averageSpeedLabel.setText("Average Speed: " + statistics.getAverageSpeed());
        averageWaitLabel.setText("Waiting Time: " + statistics.getAverageWaitingTime());
        
        List<String> trafficJamRoads = statistics.getTrafficJamRoads();
        trafficJamLabel.setText(trafficJamRoads.isEmpty() ? "No Traffic Jams" : formatTrafficJams(trafficJamRoads));
    }

    /**
     * Formats a list of roads experiencing traffic jams into an html string
     * Each traffic jam is displayed in a formatted list
     *
     * @param roads The list of road names experiencing traffic jams
     * @return A formatted HTML string displaying the traffic jams
     */
    private String formatTrafficJams(List<String> roads) {
        StringBuilder html = new StringBuilder("<html><b> Traffic Jams:</b><br>");
        roads.forEach(road -> html.append("• ").append(road).append("<br>"));
        html.append("</html>");
        return html.toString();
    }

    /**
     * To switch between editormode = true / editormode = false
     */
    private void toggleEditMode() {
        selectorEditor.toggleEditorMode();
        boolean isEditorMode = selectorEditor.getEditorMode();

        // Buttons display
        addRoadButton.setVisible(isEditorMode);
        removeButton.setVisible(isEditorMode);
        addBuildingButton.setVisible(isEditorMode);
        deselectButton.setVisible(isEditorMode);
        saveMapButton.setVisible(isEditorMode);

        System.out.println("Editor mode: " + isEditorMode);
        revalidate();
        repaint();
    }

    /**
     * Add road in editor mode
     */
    private void addRoad() {
        selectorEditor.setEditorType(SELECTABLE.ROAD);
        selectorEditor.addItem(0, 0);
    }

    /**
     *  Remove an element from the map
     */
    private void remove() {
        if (selectorEditor.isSelected()) {
            selectorEditor.delete();
            repaint();
        }
    }

    /**
     * Add building in editor mode
     */
    private void addBuilding() {
        selectorEditor.setEditorType(SELECTABLE.BUILDING);
        selectorEditor.addItem(0, 0);
    }

    /**
     * Saves the current city map to a file
     */
    private void saveMap() {
        String filename = "map.sav";
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(selectorEditor.getCity());
            System.out.println("Map saved to " + filename);
        } catch (IOException e) {
            System.err.println("Error saving: " + e.getMessage());
        }
        repaint();
    }

    /**
     * Returns to the menu
     */
    private void returnToMenu() {
        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (topFrame != null) {
            topFrame.setContentPane(new WelcomePanel(citymap));
            topFrame.revalidate();
            topFrame.repaint();
        }
    }

    public JScrollPane getScrollPane() {
        if (scrollPane == null) {
            scrollPane = new JScrollPane(this);
            scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        }
        return scrollPane;
    }
}