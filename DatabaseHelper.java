import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper {
private static final String DB_URL = "jdbc:sqlite:C:/Users/dines/Documents/flutter/src/new mini proj/new mini proj/new mini proj/new src/bank.db";

//"C:\Users\dines\Documents\flutter\src\new mini proj\new mini proj\new mini proj\new src"
    // Initialize database and tables
    public static void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            // Create accounts table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS accounts (
                    account_number TEXT PRIMARY KEY,
                    name TEXT,
                    pin INTEGER,
                    balance REAL
                )
            """);

            // Create transactions table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS transactions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    account_number TEXT,
                    type TEXT,
                    amount REAL,
                    date_time TEXT
                )
            """);

            System.out.println("✅ Database initialized successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Insert a new account
    public static void insertAccount(Account account) {
        String sql = "INSERT INTO accounts(account_number, name, pin, balance) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, account.getAccountNumber());
            pstmt.setString(2, account.getName());
            pstmt.setInt(3, account.getPin());
            pstmt.setDouble(4, account.getBalance());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Fetch an account using account number and pin
    public static Account getAccount(String accNo, int pin) {
        String sql = "SELECT * FROM accounts WHERE account_number=? AND pin=?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accNo);
            pstmt.setInt(2, pin);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Account acc = new Account(rs.getString("name"), rs.getInt("pin"), rs.getDouble("balance"));
                
                // Set account number (constructor generates random, override with DB value)
                java.lang.reflect.Field f = Account.class.getDeclaredField("accountNumber");
                f.setAccessible(true);
                f.set(acc, rs.getString("account_number"));

                return acc;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Update account balance
    public static void updateBalance(String accNo, double newBalance) {
        String sql = "UPDATE accounts SET balance=? WHERE account_number=?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, newBalance);
            pstmt.setString(2, accNo);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Insert a transaction record
    public static void insertTransaction(TransactionRecord tr) {
        String sql = "INSERT INTO transactions(account_number, type, amount, date_time) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tr.getAccountNumber());
            pstmt.setString(2, tr.getType());
            pstmt.setDouble(3, tr.getAmount());
            pstmt.setString(4, tr.getDateTime().toString());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Fetch all transactions for an account
    public static List<TransactionRecord> getTransactions(String accNo) {
        List<TransactionRecord> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_number=? ORDER BY date_time DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accNo);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                TransactionRecord tr = new TransactionRecord(
                    rs.getString("account_number"),
                    rs.getString("type"),
                    rs.getDouble("amount")
                );
                transactions.add(tr);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return transactions;
    }

    // Delete an account and its transactions
    public static void deleteAccount(String accNo, int pin) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {

            // Delete from accounts table
            PreparedStatement delAcc = conn.prepareStatement("DELETE FROM accounts WHERE account_number=? AND pin=?");
            delAcc.setString(1, accNo);
            delAcc.setInt(2, pin);
            int rows = delAcc.executeUpdate();

            if (rows > 0) {
                // Delete related transactions
                PreparedStatement delTrans = conn.prepareStatement("DELETE FROM transactions WHERE account_number=?");
                delTrans.setString(1, accNo);
                delTrans.executeUpdate();

                System.out.println("✅ Account " + accNo + " closed successfully.");
            } else {
                System.out.println("❌ Account not found or incorrect PIN.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
