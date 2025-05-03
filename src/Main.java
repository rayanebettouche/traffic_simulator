import model.map.CityMap;
import controller.MapEditorController;
import view.MainFrame;

public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            CityMap cityMap = new CityMap(20, 20);
            MapEditorController editorController = new MapEditorController(cityMap);
            MainFrame frame = new MainFrame(cityMap, editorController);
            frame.setVisible(true);
        });
    }
}
