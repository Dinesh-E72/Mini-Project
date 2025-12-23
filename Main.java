import java.util.*;

public class Main {
    public static void main(String[] args) {
        DatabaseHelper.initializeDatabase();
        Scanner sc = new Scanner(System.in);
        Bank bank = new Bank();

        while (true) {
            System.out.println("\n---- Bank Menu ----");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Print Statement (Current Session)");
            System.out.println("5. Export Full Transaction History (PDF)");
            System.out.println("6. Close Account");
            System.out.println("7. Exit");
            System.out.print("Choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> bank.createAccount(sc);
                case 2 -> bank.deposit(sc);
                case 3 -> bank.withdraw(sc);
                case 4 -> bank.printSessionStatement();
                case 5 -> bank.exportStatementToPDF(sc);
                case 6 -> bank.closeAccount(sc);
                case 7 -> { System.out.println("👋 Thanks for using Bank!"); return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }
}
