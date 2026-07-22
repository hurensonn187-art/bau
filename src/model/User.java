package model;

public class User {
    private final String username;
    private final Role role;
    private double balance;

    public User(String username, Role role, double balance) {
        this.username = username;
        this.role = role;
        this.balance = balance;
    }

    public String getUsername() { return username; }
    public Role getRole() { return role; }
    public double getBalance() { return balance; }
    public void deductBalance(double amount) { this.balance -= amount; }
    public void addBalance(double amount) { this.balance += amount; }
}