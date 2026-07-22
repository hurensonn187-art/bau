package model;

import model.House;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class CityMapPanel extends JPanel {

    private final List<House> houses;
    private House selectedHouse;
    private Point selectedGridPlot;
    private OnPlotClickListener clickListener;

    public interface OnPlotClickListener {
        void onHouseClicked(House house);
        void onEmptyPlotClicked(int x, int y);
    }

    public CityMapPanel(List<House> houses, OnPlotClickListener listener) {
        this.houses = houses;
        this.clickListener = listener;
        setBackground(new Color(118, 186, 110)); // Gras-Grün

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int gridX = (e.getX() / 80) * 80;
                int gridY = (e.getY() / 80) * 80;

                House clickedHouse = findHouseAt(gridX, gridY);
                if (clickedHouse != null) {
                    selectedHouse = clickedHouse;
                    selectedGridPlot = null;
                    if (clickListener != null) clickListener.onHouseClicked(clickedHouse);
                } else {
                    selectedHouse = null;
                    selectedGridPlot = new Point(gridX, gridY);
                    if (clickListener != null) clickListener.onEmptyPlotClicked(gridX, gridY);
                }
                repaint();
            }
        });
    }

    private House findHouseAt(int x, int y) {
        for (House h : houses) {
            if (h.getX() == x && h.getY() == y) return h;
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Grid-Muster (Bauplätze)
        g2.setColor(new Color(100, 160, 90));
        for (int x = 0; x < getWidth(); x += 80) {
            for (int y = 0; y < getHeight(); y += 80) {
                g2.drawRect(x, y, 80, 80);
            }
        }

        // Häuser & Baustellen zeichnen
        // --- Innerhalb der paintComponent-Methode in CityMapPanel.java ---

        for (House h : houses) {
            int x = h.getX();
            int y = h.getY();

            if (h.isBuilt()) {
                double price = h.getPrice();

                if (price < 100000) {
                    // ==========================================
                    // 1. KLEINE HÜTTE (< 100.000 €)
                    // ==========================================
                    // Holzwände
                    g2.setColor(new Color(139, 69, 19));
                    g2.fillRect(x + 15, y + 30, 50, 40);

                    // Reet-/Holzdach
                    g2.setColor(new Color(101, 67, 33));
                    int[] xRoof = {x + 10, x + 40, x + 70};
                    int[] yRoof = {y + 30, y + 10, y + 30};
                    g2.fillPolygon(xRoof, yRoof, 3);

                    // Kleine Tür
                    g2.setColor(new Color(70, 40, 20));
                    g2.fillRect(x + 33, y + 50, 14, 20);

                    // Ein kleines Fenster
                    g2.setColor(new Color(173, 216, 230));
                    g2.fillRect(x + 20, y + 40, 10, 10);

                } else if (price <= 500000) {
                    // ==========================================
                    // 2. STANDARD-HAUS (100.000 € bis 500.000 €)
                    // ==========================================
                    // Wand (Klassisches Blau/Grau)
                    g2.setColor(new Color(70, 130, 180));
                    g2.fillRect(x + 10, y + 25, 60, 45);

                    // Ziegeldach (Rot)
                    g2.setColor(new Color(178, 34, 34));
                    int[] xRoof = {x + 5, x + 40, x + 75};
                    int[] yRoof = {y + 25, y + 5, y + 25};
                    g2.fillPolygon(xRoof, yRoof, 3);

                    // 2 Fenster mit weißem Rahmen
                    g2.setColor(Color.WHITE);
                    g2.fillRect(x + 18, y + 35, 12, 12);
                    g2.fillRect(x + 50, y + 35, 12, 12);

                    // Braune Holztür
                    g2.setColor(new Color(101, 67, 33));
                    g2.fillRect(x + 34, y + 45, 12, 25);

                } else {
                    // ==========================================
                    // 3. LUXUS-VILLA (> 500.000 €)
                    // ==========================================
                    // Moderner weißer Betonbau (2 Etagen)
                    g2.setColor(new Color(240, 240, 245));
                    g2.fillRect(x + 5, y + 15, 70, 55);

                    // Flachdach mit Vergoldung/Kante
                    g2.setColor(new Color(218, 165, 32)); // Gold
                    g2.fillRect(x + 3, y + 10, 74, 6);

                    // Große Panorama-Glasfronten (Hellblau glänzend)
                    g2.setColor(new Color(135, 206, 250));
                    g2.fillRect(x + 10, y + 20, 25, 20); // Fenster OG
                    g2.fillRect(x + 45, y + 20, 25, 20); // Fenster OG
                    g2.fillRect(x + 10, y + 45, 25, 25); // Panorama unten

                    // Moderne dunkle Glastür
                    g2.setColor(new Color(40, 40, 50));
                    g2.fillRect(x + 45, y + 45, 18, 25);
                }

            } else if (h.isOrdered()) {
                // Baustelle (unverändert)
                g2.setColor(new Color(240, 200, 60));
                g2.fillRect(x + 10, y + 10, 60, 60);
                g2.setColor(Color.BLACK);
                g2.drawRect(x + 10, y + 10, 60, 60);
                g2.drawString("🏗️ Bau", x + 18, y + 45);
            }

            // Beschriftung unter dem Haus (Name & Preis-Indikator)
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.drawString(h.getName(), x + 5, y + 76);

            // Auswahlrahmen
            if (h == selectedHouse) {
                g2.setColor(Color.RED);
                g2.setStroke(new BasicStroke(3));
                g2.drawRect(x + 2, y + 2, 76, 76);
                g2.setStroke(new BasicStroke(1));
            }
        }
    }
}