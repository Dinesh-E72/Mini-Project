import java.util.Random;

public class Account {
    private String accountNumber;
    private String name;
    private int pin;
    private double balance;

    public Account(String name, int pin, double initialDeposit) {
        this.accountNumber = generateAccountNumber();
        this.name = name;
        this.pin = pin;
        this.balance = initialDeposit;
    }

    private String generateAccountNumber() {
        Random rand = new Random();
        int num = 100000 + rand.nextInt(900000);
        return "ACC" + num;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getName() { return name; }
    public int getPin() { return pin; }
    public double getBalance() { return balance; }

    public void deposit(double amount) { balance += amount; }
    public boolean withdraw(double amount) {
        if (amount <= balance) {
            balance -= amount;
            return true;
        }
        return false;
    }

    public void setBalance(double balance) { this.balance = balance; }
}
