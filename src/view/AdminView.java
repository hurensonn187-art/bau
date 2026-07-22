package view;

import controller.CityController;
import model.House;
import model.User;

public class AdminView {
    private final CityController controller;

    public AdminView(CityController controller) {
        this.controller = controller;
    }

    public void showDashboard(User admin) {
        System.out.println("\n=== 👑 ADMIN DASHBOARD (" + admin.getUsername() + ") ===");
        System.out.println("Guthaben: " + admin.getBalance() + " €");
        System.out.println("Alle Häuser im System:");

        for (House h : controller.getHouses()) {
            System.out.println("- [" + h.getId() + "] " + h.getName()
                    + " | Preis: " + h.getPrice()
                    + " | Beauftragt: " + h.isOrdered()
                    + " | Gebaut: " + h.isBuilt());
        }
        System.out.println("==========================================");
    }
}