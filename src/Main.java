import controller.CityController;
import controller.GameWindow;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Swing GUI immer auf dem Event Dispatch Thread (EDT) starten
        SwingUtilities.invokeLater(() -> {
            // 1. Controller initialisieren
            CityController controller = new CityController();

            // 2. GUI Fenster starten
            GameWindow gameWindow = new GameWindow(controller);
            gameWindow.setVisible(true);
        });
    }
}