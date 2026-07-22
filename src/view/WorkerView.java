package view;

import controller.CityController;
import model.House;
import model.User;

public class WorkerView {
    private final CityController controller;

    public WorkerView(CityController controller) {
        this.controller = controller;
    }

    public void showWorkList(User worker) {
        System.out.println("\n=== 👷 BAUARBEITER-ANSICHT (" + worker.getUsername() + ") ===");
        System.out.println("Verfügbare Bauaufträge:");

        for (House h : controller.getHouses()) {
            if (h.isOrdered() && !h.isBuilt()) {
                System.out.println("-> ID " + h.getId() + ": " + h.getName() + " (Bereit zum Bauen)");
            }
        }
        System.out.println("----------------------------------------------");
    }

    public void triggerMinigameAndBuild(User worker, House house) {
        System.out.println("Starte Bauarbeiten für: " + house.getName());
        controller.buildHouse(worker, house);
    }
}