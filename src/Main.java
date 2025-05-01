import javax.swing.SwingUtilities;
import controller.SimulationController;
import view.MainFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimulationController controller = new SimulationController();
            new MainFrame(controller);
        });
    }
}