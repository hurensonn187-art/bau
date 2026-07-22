package model;

public class House {
    private final int id;
    private final String name;
    private double price;
    private boolean isBuilt;
    private boolean isOrdered;
    private int x; // X-Position auf der Karte (Pixel oder Grid)
    private int y; // Y-Position auf der Karte

    public House(int id, String name, double price, int x, int y) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.isBuilt = false;
        this.isOrdered = false;
        this.x = x;
        this.y = y;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public boolean isBuilt() { return isBuilt; }
    public void setBuilt(boolean built) { isBuilt = built; }
    public boolean isOrdered() { return isOrdered; }
    public void setOrdered(boolean ordered) { isOrdered = ordered; }
    public int getX() { return x; }
    public int getY() { return y; }
}