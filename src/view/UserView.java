package view;

import controller.CityController;
import model.House;
import model.User;

public class UserView {
    private final CityController controller;

    public UserView(CityController controller) {
        this.controller = controller;
    }

    public void showMarketplace(User user) {
        System.out.println("\n=== 🏠 IMMOBILIENMARKT (" + user.getUsername() + ") ===");
        System.out.println("Dein Kontostand: " + user.getBalance() + " €");
        System.out.println("Zum Verkauf stehende Häuser:");

        for (House h : controller.getHouses()) {
            if (h.isBuilt()) {
                System.out.println("-> [" + h.getId() + "] " + h.getName() + " - " + h.getPrice() + " €");
            }
        }
        System.out.println("----------------------------------------");
    }
}