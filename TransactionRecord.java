import java.time.LocalDateTime;

public class TransactionRecord {
    private String accountNumber;
    private String type;
    private double amount;
    private LocalDateTime dateTime;

    public TransactionRecord(String accountNumber, String type, double amount) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.dateTime = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return dateTime + " | " + type + " | ₹" + amount;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public LocalDateTime getDateTime() { return dateTime; }
}
