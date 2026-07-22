package controller;

import model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CityController {
    private final List<House> houses = new ArrayList<>();
    private int houseCounter = 1;

    // --- VERKÄUFER: Auftrag erteilen ---
    public void orderHouse(User user, String houseName, double price, int x, int y) {
        if (user.getRole() != Role.SELLER && user.getRole() != Role.ADMIN) {
            System.out.println("Keine Berechtigung!");
            return;
        }
        House house = new House(houseCounter++, houseName, price, x, y);
        house.setOrdered(true);
        houses.add(house);
        System.out.println("Auftrag erteilt für: " + houseName + " an Position (" + x + ", " + y + ")");
    }
    
    // --- ADMIN: Schnelles Geld aufladen ---
    public void addAdminCash(User user, double amount) {
        if (user.getRole() == Role.ADMIN) {
            user.addBalance(amount);
            System.out.println("Admin-Guthaben erhöht um: " + amount + " €");
        } else {
            System.out.println("Keine Admin-Berechtigung!");
        }
    }

    // --- BAUARBEITER: Minispiel starten & bauen ---
    public void buildHouse(User user, House house) {
        if (user.getRole() != Role.WORKER && user.getRole() != Role.ADMIN) {
            System.out.println("Keine Berechtigung!");
            return;
        }

        if (!house.isOrdered()) {
            System.out.println("Dieses Haus wurde nicht beauftragt!");
            return;
        }

        System.out.println("\n--- MINISPIEL: Bauarbeiten laufen... ---");
        boolean success = playMinigame();

        if (success) {
            house.setBuilt(true);
            user.addBalance(200.0); // Belohnung für den Bauarbeiter
            System.out.println("Haus erfolgreich gebaut! Belohnung erhalten: 200 €");
        } else {
            System.out.println("Bau fehlgeschlagen! Versuche es erneut.");
        }
    }

    // Minispiel-Logik (Beispiel: Reaktions-/Quick-Time-Event)
    private boolean playMinigame() {
        Scanner scanner = new Scanner(System.in);
        int targetNumber = (int) (Math.random() * 10) + 1;
        System.out.println("Drücke die Taste für die richtige Zahl [1-10]: " + targetNumber);

        long startTime = System.currentTimeMillis();
        int input = scanner.nextInt();
        long endTime = System.currentTimeMillis();

        // Bedingung: Richtiges Ergebnis + unter 5 Sekunden Reaktionszeit
        return input == targetNumber && (endTime - startTime) < 5000;
    }

    // --- NUTZER: Haus kaufen ---
    public void buyHouse(User user, House house) {
        if (user.getRole() != Role.USER && user.getRole() != Role.ADMIN) {
            System.out.println("Keine Berechtigung!");
            return;
        }

        if (!house.isBuilt()) {
            System.out.println("Das Haus ist noch nicht fertig gebaut!");
            return;
        }

        if (user.getBalance() >= house.getPrice()) {
            user.deductBalance(house.getPrice());
            houses.remove(house);
            System.out.println("Glückwunsch! " + house.getName() + " gekauft.");
        } else {
            System.out.println("Nicht genug Guthaben!");
        }
    }

    public List<House> getHouses() { return houses; }
}