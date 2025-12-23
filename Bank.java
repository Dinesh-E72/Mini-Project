import java.util.*;
import java.io.FileOutputStream;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

public class Bank {
    
    private final List<TransactionRecord> sessionTransactions = new ArrayList<>();
    private final Stack<TransactionRecord> transactionStack = new Stack<>();

    public void createAccount(Scanner sc) {
        System.out.print("Enter your name: ");
        String name = sc.nextLine();
        System.out.print("Set a 4-digit PIN: ");
        int pin = sc.nextInt();
        System.out.print("Initial deposit: ");
        double dep = sc.nextDouble();
        sc.nextLine(); // consume newline

        Account acc = new Account(name, pin, dep);
        DatabaseHelper.insertAccount(acc);
        System.out.println("✅ Account created successfully!");
        System.out.println("Your Account Number: " + acc.getAccountNumber());
    }

    public void deposit(Scanner sc) {
        System.out.print("Account Number: ");
        String accNo = sc.next();
        System.out.print("PIN: ");
        int pin = sc.nextInt();

        Account acc = DatabaseHelper.getAccount(accNo, pin);
        if (acc == null) {
            System.out.println("❌ Invalid account or PIN.");
            return;
        }

        System.out.print("Amount to deposit: ");
        double amount = sc.nextDouble();

        acc.deposit(amount);
        DatabaseHelper.updateBalance(accNo, acc.getBalance());

        TransactionRecord tr = new TransactionRecord(accNo, "Deposit", amount);
        DatabaseHelper.insertTransaction(tr);

     
        sessionTransactions.add(tr);
        transactionStack.push(tr);

        System.out.println("✅ Deposit successful! Balance: ₹" + acc.getBalance());
    }

  
    public void withdraw(Scanner sc) {
        System.out.print("Account Number: ");
        String accNo = sc.next();
        System.out.print("PIN: ");
        int pin = sc.nextInt();

        Account acc = DatabaseHelper.getAccount(accNo, pin);
        if (acc == null) {
            System.out.println("❌ Invalid account or PIN.");
            return;
        }

        System.out.print("Amount to withdraw: ");
        double amount = sc.nextDouble();

        if (acc.withdraw(amount)) {
            DatabaseHelper.updateBalance(accNo, acc.getBalance());
            TransactionRecord tr = new TransactionRecord(accNo, "Withdraw", amount);
            DatabaseHelper.insertTransaction(tr);

            // Store in both ArrayList and Stack
            sessionTransactions.add(tr);
            transactionStack.push(tr);

            System.out.println("✅ Withdrawal successful! Balance: ₹" + acc.getBalance());
        } else {
            System.out.println("❌ Insufficient funds.");
        }
    }

   
    public void printSessionStatement() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Account Number for session statement: ");
        String accNo = sc.next();
        System.out.print("Enter PIN: ");
        int pin = sc.nextInt();

        Account acc = DatabaseHelper.getAccount(accNo, pin);
        if (acc == null) {
            System.out.println("❌ Invalid account or PIN.");
            return;
        }

        System.out.println("\n---- Recent Transactions for Account " + accNo + " ----");


        boolean hasTransactions = false;
        Stack<TransactionRecord> tempStack = new Stack<>();

      
        for (TransactionRecord tr : transactionStack) {
            if (tr.getAccountNumber().equals(accNo)) {
                tempStack.push(tr);
            }
        }

        while (!tempStack.isEmpty()) {
            TransactionRecord tr = tempStack.pop();
            System.out.println(tr.getDateTime() + " | " + tr.getType() + " | ₹" + tr.getAmount());
            hasTransactions = true;
        }

        if (!hasTransactions) {
            System.out.println("No transactions yet for this account in current session.");
        }
    }
    public void exportStatementToPDF(Scanner sc) {
        System.out.print("Enter Account Number: ");
        String accNo = sc.next();
        System.out.print("Enter PIN: ");
        int pin = sc.nextInt();

        Account acc = DatabaseHelper.getAccount(accNo, pin);
        if (acc == null) {
            System.out.println("❌ Invalid account or PIN.");
            return;
        }

        List<TransactionRecord> transactions = DatabaseHelper.getTransactions(accNo);
        if (transactions.isEmpty()) {
            System.out.println("No transactions for this account.");
            return;
        }

        String fileName = "Statement_" + accNo + ".pdf";
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            document.add(new Paragraph("Bank Statement", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
            document.add(new Paragraph("Account Number: " + accNo));
            document.add(new Paragraph("Account Holder: " + acc.getName()));
            document.add(new Paragraph("Generated on: " + java.time.LocalDateTime.now()));
            document.add(new Paragraph("\n"));

            PdfPTable table = new PdfPTable(3);
            table.addCell("Date & Time");
            table.addCell("Transaction Type");
            table.addCell("Amount (₹)");

            for (TransactionRecord tr : transactions) {
                table.addCell(tr.getDateTime().toString());
                table.addCell(tr.getType());
                table.addCell(String.valueOf(tr.getAmount()));
            }

            document.add(table);
            document.close();
            System.out.println("✅ PDF saved: " + fileName);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    
    public void closeAccount(Scanner sc) {
        System.out.print("Enter Account Number: ");
        String accNo = sc.next();
        System.out.print("Enter PIN: ");
        int pin = sc.nextInt();
        DatabaseHelper.deleteAccount(accNo, pin);
    }


  

}
