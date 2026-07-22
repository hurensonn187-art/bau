package controller;

import controller.CityController;
import model.CityMapPanel;
import model.House;
import model.Role;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class GameWindow extends JFrame implements CityMapPanel.OnPlotClickListener {

    private final CityController controller;
    private final User[] users;
    private User currentUser;

    private JLabel lblUserInfo;
    private JTable houseTable;
    private DefaultTableModel tableModel;
    private JTextArea logArea;
    private CityMapPanel mapPanel;

    private int lastClickedX = -1;
    private int lastClickedY = -1;
    private House selectedHouseFromMap = null;

    public GameWindow(CityController controller) {
        this.controller = controller;

        this.users = new User[]{
                new User("Boss_Admin", Role.ADMIN, 999999),
                new User("Bob_Seller", Role.SELLER, 1000),
                new User("Bob_Builder", Role.WORKER, 100),
                new User("Alice_Buyer", Role.USER, 500000)
        };
        this.currentUser = users[0];

        setTitle("CityPlanner Game - Interaktive Karte");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- TOP PANEL ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topPanel.setBackground(new Color(230, 235, 240));

        lblUserInfo = new JLabel();
        updateUserInfo();

        JButton btnSwitchUser = new JButton("👥 Nutzer wechseln");
        btnSwitchUser.addActionListener(e -> showUserSwitchDialog());

        topPanel.add(lblUserInfo);
        topPanel.add(btnSwitchUser);
        add(topPanel, BorderLayout.NORTH);

        // --- CENTER: MAP & TABELLE SPLIT ---
        mapPanel = new CityMapPanel(controller.getHouses(), this);
        mapPanel.setPreferredSize(new Dimension(500, 400));

        String[] columnNames = {"ID", "Name", "Preis (€)", "Beauftragt?", "Gebaut?", "X/Y"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        houseTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(houseTable);

        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, mapPanel, tableScrollPane);
        centerSplit.setResizeWeight(0.55);

        // --- BOTTOM LOG ---
        logArea = new JTextArea(6, 50);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane logScrollPane = new JScrollPane(logArea);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, centerSplit, logScrollPane);
        mainSplit.setResizeWeight(0.70);
        add(mainSplit, BorderLayout.CENTER);

        // --- EAST PANEL: AKTIONEN ---
        JPanel actionPanel = new JPanel();
        actionPanel.setLayout(new BoxLayout(actionPanel, BoxLayout.Y_AXIS));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnOrder = new JButton("1. Haus auf Parzelle planen");
        JButton btnBuild = new JButton("2. Haus bauen (Minispiel)");
        JButton btnBuy = new JButton("3. Haus kaufen");
        JButton btnStockMinigame = new JButton("📈 Börsen-Minispiel (Käufer)");
        JButton btnAdminMoney = new JButton("👑 Admin: +100.000 €");
        JButton btnRefresh = new JButton("🔄 Karte aktualisieren");

        Dimension btnSize = new Dimension(200, 35);
        for (JButton btn : new JButton[]{btnOrder, btnBuild, btnBuy, btnStockMinigame, btnAdminMoney, btnRefresh}) {
            btn.setMaximumSize(btnSize);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            actionPanel.add(btn);
            actionPanel.add(Box.createRigidArea(new Dimension(0, 8)));
            add(actionPanel, BorderLayout.EAST);
        }

        // --- HANDLER ---
        btnOrder.addActionListener(e -> handleOrderHouse());
        btnBuild.addActionListener(e -> handleBuildHouse());
        btnBuy.addActionListener(e -> handleBuyHouse());
        btnStockMinigame.addActionListener(e -> handleBuyerMinigame());
        btnAdminMoney.addActionListener(e -> handleAdminAddMoney());
        btnRefresh.addActionListener(e -> refreshAll());

        log("Klicke auf ein freies Feld auf der Karte, um als Verkäufer ein Haus zu beauftragen!");
        refreshAll();
    }
    // =========================================================================
// 👑 ADMIN-FUNKTION: Schnell Geld aufladen
// =========================================================================
    private void handleAdminAddMoney() {
        if (currentUser.getRole() != Role.ADMIN) {
            JOptionPane.showMessageDialog(this,
                    "Nur der Admin darf diesen Cheat nutzen!",
                    "Keine Rechte",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        double cheatAmount = 100000.0;
        currentUser.addBalance(cheatAmount);
        log("💰 [ADMIN CHEAT] " + currentUser.getUsername() + " hat sich " + String.format("%.2f", cheatAmount) + " € gutgeschrieben!");
        refreshAll();
    }

    // =========================================================================
// 📈 KÄUFER-MINISPIEL: Börsen-Trading (Großer Gewinn möglich)
// =========================================================================
    private void handleBuyerMinigame() {
        if (currentUser.getRole() != Role.USER && currentUser.getRole() != Role.ADMIN) {
            JOptionPane.showMessageDialog(this,
                    "Nur Käufer oder Admins dürfen an der Börse spekulieren!",
                    "Keine Rechte",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Minispiel: Zufälliger Multiplikator & Mathe- / Reaktionsaufgabe
        int a = (int) (Math.random() * 20) + 10;
        int b = (int) (Math.random() * 20) + 10;
        int expectedResult = a * b;

        long startTime = System.currentTimeMillis();

        String inputStr = JOptionPane.showInputDialog(this,
                "📈 BÖRSEN-SPEKULATION:\nLöse die Aufgabe unter 6 Sekunden für den maximalen Gewinn!\n\n"
                        + "Berechne: " + a + " * " + b,
                "Börsen-Trade",
                JOptionPane.QUESTION_MESSAGE);

        long endTime = System.currentTimeMillis();

        if (inputStr != null) {
            try {
                int result = Integer.parseInt(inputStr);
                long timeTaken = (endTime - startTime) / 1000;

                if (result == expectedResult && timeTaken <= 6) {
                    // Bei Erfolg: Hohe Belohnung zwischen 50.000 € und 150.000 €
                    double reward = 50000 + (Math.random() * 100000);
                    currentUser.addBalance(reward);
                    log("🚀 [BÖRSE SUCCESS] Richtig gerechnet in " + timeTaken + "s! Gewinn: +" + String.format("%.2f", reward) + " €");
                } else if (result == expectedResult) {
                    // Richtig, aber zu langsam -> kleiner Gewinn
                    double reward = 10000.0;
                    currentUser.addBalance(reward);
                    log("⏱️ [BÖRSE] Richtig, aber etwas zu langsam (" + timeTaken + "s). Gewinn: +" + String.format("%.2f", reward) + " €");
                } else {
                    // Falsch gerechnet -> kleiner Verlust
                    double loss = 5000.0;
                    currentUser.deductBalance(loss);
                    log("📉 [BÖRSE FAIL] Falsches Ergebnis (" + result + " statt " + expectedResult + "). Verlust: -" + String.format("%.2f", loss) + " €");
                }
            } catch (NumberFormatException ex) {
                log("❌ Ungültige Eingabe beim Börsen-Minispiel.");
            }
        }
        refreshAll();
    }

    // --- MAP INTERACTION LISTENERS ---
    @Override
    public void onHouseClicked(House house) {
        this.selectedHouseFromMap = house;
        this.lastClickedX = house.getX();
        this.lastClickedY = house.getY();
        log("📍 Haus ausgewählt: " + house.getName() + " [Gebaut: " + house.isBuilt() + "]");
    }

    @Override
    public void onEmptyPlotClicked(int x, int y) {
        this.selectedHouseFromMap = null;
        this.lastClickedX = x;
        this.lastClickedY = y;
        log("🟩 Freie Parzelle ausgewählt bei (" + x + ", " + y + ")");
    }

    private void updateUserInfo() {
        lblUserInfo.setText(String.format("👤 Angemeldet als: %s (%s) | Guthaben: %.2f €",
                currentUser.getUsername(), currentUser.getRole(), currentUser.getBalance()));
    }

    private void log(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public void refreshAll() {
        tableModel.setRowCount(0);
        for (House h : controller.getHouses()) {
            tableModel.addRow(new Object[]{
                    h.getId(), h.getName(), String.format("%.2f", h.getPrice()),
                    h.isOrdered() ? "Ja" : "Nein", h.isBuilt() ? "Ja" : "Nein",
                    "(" + h.getX() + "," + h.getY() + ")"
            });
        }
        updateUserInfo();
        mapPanel.repaint();
    }

    // --- AKTIONEN ---
    private void handleOrderHouse() {
        if (currentUser.getRole() != Role.SELLER && currentUser.getRole() != Role.ADMIN) {
            JOptionPane.showMessageDialog(this, "Nur Verkäufer oder Admins dürfen Häuser in Auftrag geben!", "Keine Rechte", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (lastClickedX == -1 || selectedHouseFromMap != null) {
            JOptionPane.showMessageDialog(this, "Bitte klicke zuerst auf ein FREIES Feld auf der Karte!", "Hinweis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Name des Hauses:", "Villa Sonnenschein");
        if (name == null || name.trim().isEmpty()) return;

        String priceStr = JOptionPane.showInputDialog(this, "Preis des Hauses (€):", "250000");
        try {
            double price = Double.parseDouble(priceStr);
            controller.orderHouse(currentUser, name, price, lastClickedX, lastClickedY);
            log("🛒 [" + currentUser.getUsername() + "] Auftrag erteilt für: " + name + " an Pos (" + lastClickedX + "," + lastClickedY + ")");
            refreshAll();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ungültiger Preis!", "Fehler", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleBuildHouse() {
        House houseToBuild = getSelectedHouse();
        if (houseToBuild == null) return;

        if (currentUser.getRole() != Role.WORKER && currentUser.getRole() != Role.ADMIN) {
            JOptionPane.showMessageDialog(this, "Nur Bauarbeiter oder Admins dürfen bauen!", "Keine Rechte", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (houseToBuild.isBuilt()) {
            JOptionPane.showMessageDialog(this, "Dieses Haus steht bereits!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int targetNumber = (int) (Math.random() * 10) + 1;
        long startTime = System.currentTimeMillis();

        String inputStr = JOptionPane.showInputDialog(this,
                "🏗️ MINISPIEL:\nGib die Zahl [" + targetNumber + "] innerhalb von 5 Sekunden ein!",
                "Bauarbeiten laufen...", JOptionPane.QUESTION_MESSAGE);

        long endTime = System.currentTimeMillis();

        if (inputStr != null) {
            try {
                int input = Integer.parseInt(inputStr);
                if (input == targetNumber && (endTime - startTime) < 5000) {
                    houseToBuild.setBuilt(true);
                    currentUser.addBalance(200.0);
                    log("🔨 [" + currentUser.getUsername() + "] Haus \"" + houseToBuild.getName() + "\" fertig gebaut! Belohnung: 200 €");
                } else {
                    log("❌ [" + currentUser.getUsername() + "] Bau fehlgeschlagen! (Zu langsam oder falsche Zahl)");
                }
            } catch (NumberFormatException ex) {
                log("❌ Ungültige Eingabe.");
            }
        }
        refreshAll();
    }

    private void handleBuyHouse() {
        House houseToBuy = getSelectedHouse();
        if (houseToBuy == null) return;

        double price = houseToBuy.getPrice();
        controller.buyHouse(currentUser, houseToBuy);

        if (!controller.getHouses().contains(houseToBuy)) {
            log("🏠 [" + currentUser.getUsername() + "] Hat \"" + houseToBuy.getName() + "\" gekauft!");
        } else {
            log("❌ [" + currentUser.getUsername() + "] Kauf fehlgeschlagen! (Zu wenig Geld oder Haus nicht fertig)");
        }
        refreshAll();
    }

    private House getSelectedHouse() {
        if (selectedHouseFromMap != null) return selectedHouseFromMap;

        int selectedRow = houseTable.getSelectedRow();
        if (selectedRow != -1) {
            int houseId = (int) tableModel.getValueAt(selectedRow, 0);
            return controller.getHouses().stream().filter(h -> h.getId() == houseId).findFirst().orElse(null);
        }

        JOptionPane.showMessageDialog(this, "Wähle zuerst ein Haus auf der Karte oder in der Tabelle aus!", "Hinweis", JOptionPane.WARNING_MESSAGE);
        return null;
    }

    private void showUserSwitchDialog() {
        String[] options = new String[users.length];
        for (int i = 0; i < users.length; i++) {
            options[i] = users[i].getUsername() + " (" + users[i].getRole() + ")";
        }

        int choice = JOptionPane.showOptionDialog(this, "Wähle einen Nutzer aus:", "Nutzer wechseln",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

        if (choice >= 0 && choice < users.length) {
            currentUser = users[choice];
            log("👤 Gewechselt zu: " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
            updateUserInfo();
        }
    }
}