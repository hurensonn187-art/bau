package view;

import controller.CityController;
import model.User;

public class SellerView {
    private final CityController controller;

    public SellerView(CityController controller) {
        this.controller = controller;
    }

    public void showSellerMenu(User seller) {
        System.out.println("\n=== 💼 VERKÄUFER-PANEL (" + seller.getUsername() + ") ===");
        System.out.println("Aktion: Beauftrage ein neues Projekt...");
    }

    public void createOrder(User seller, String houseName, double price) {
        controller.orderHouse(seller, houseName, price, 0, 0);
    }
}