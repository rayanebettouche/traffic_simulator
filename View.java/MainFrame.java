import javax.swing.JFrame;
import java.awt.*;

public class MainFrame {

    public static void main(String[] args) {
        JFrame mainFrame = new JFrame();
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        mainFrame.setSize(toolkit.getScreenSize());
        mainFrame.setVisible(true);

    }
}