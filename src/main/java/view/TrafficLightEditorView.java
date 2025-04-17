package view;

import java.awt.GridLayout;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import model.TrafficLight;
import model.TrafficLight.Light;
import model.TrafficLight.SignalType;

public class TrafficLightEditorView extends JPanel {
	private JTextField redField, greenField, yellowField;
	private JComboBox<String> directionComboBox;
	private TrafficLight trafficLight;
	private Map<SignalType, Light> trafficLightDurations;

	public TrafficLightEditorView(TrafficLight trafficLight){
		this.trafficLight = trafficLight;


		setLayout(new GridLayout(5, 2));

        // Init for each direction
        trafficLightDurations = new HashMap<>();
		List<Light> lights = trafficLight.getLights();
		for (Light light: lights){
			trafficLightDurations.put(light.getType(), light);
		}

        add(new JLabel("Direction :"));
        directionComboBox = new JComboBox<>(trafficLightDurations.keySet().toArray(new String[0]));
        add(directionComboBox);

        add(new JLabel("Red (ms) :"));
        redField = new JTextField();
        add(redField);

        add(new JLabel("Green (ms) :"));
        greenField = new JTextField();
        add(greenField);

        add(new JLabel("Yellow (ms) :"));
        yellowField = new JTextField();
        add(yellowField);

        // Button Apply
        JButton applyButton = new JButton("Apply");
        add(applyButton);

        directionComboBox.addActionListener(e -> updateFields());

        applyButton.addActionListener(e -> updateDurations());

        updateFields();
        
        setVisible(true);
    }

    private void updateFields() {
        SignalType selectedDirection = SignalType.valueOf((String)directionComboBox.getSelectedItem());
        int redDurations = trafficLightDurations.get(selectedDirection).getRedDuration();
		int greenDurations = trafficLightDurations.get(selectedDirection).getGreenDuration();
		int yellowDurations = trafficLightDurations.get(selectedDirection).getYellowDuration();
        redField.setText(String.valueOf(redDurations));
        greenField.setText(String.valueOf(greenDurations));
        yellowField.setText(String.valueOf(yellowDurations));
    }

    private void updateDurations() {
        try {
            SignalType selectedDirection = SignalType.valueOf((String)directionComboBox.getSelectedItem());
            int red = Integer.parseInt(redField.getText());
            int green = Integer.parseInt(greenField.getText());
            int yellow = Integer.parseInt(yellowField.getText());

			trafficLightDurations.get(selectedDirection).setRedDuration(red);
			trafficLightDurations.get(selectedDirection).setGreenDuration(green);
			trafficLightDurations.get(selectedDirection).setYellowDuration(yellow);
            JOptionPane.showMessageDialog(this, "Updated durations for " + selectedDirection);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input, please enter numbers!");
        }
    }

    public Map<SignalType, Light> getTrafficLightDurations() {
        return trafficLightDurations;
    }


}
