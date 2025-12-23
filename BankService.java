import java.util.*; // For java.util.List, ArrayList, etc.
import java.io.FileOutputStream;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;

public class BankService {


public String createAccount(String name, String pin, double amount) {
    try {
        int pinInt = Integer.parseInt(pin);
        Account acc = new Account(name, pinInt, amount);
        DatabaseHelper.insertAccount(acc);

        TransactionRecord tr = new TransactionRecord(acc.getAccountNumber(), "Deposit", amount);
        DatabaseHelper.insertTransaction(tr);

        return "✅ Account created successfully!\nYour Account Number: " + acc.getAccountNumber();
    } catch (Exception e) {
        return "❌ Error creating account: " + e.getMessage();
    }
}

public String deposit(String accNo, String pin, double amount) {
    try {
        int pinInt = Integer.parseInt(pin);
        Account acc = DatabaseHelper.getAccount(accNo, pinInt);
        if (acc == null) return "❌ Invalid account or PIN.";

        acc.deposit(amount);
        DatabaseHelper.updateBalance(accNo, acc.getBalance());
        DatabaseHelper.insertTransaction(new TransactionRecord(accNo, "Deposit", amount));

        return "✅ Deposit successful! Balance: ₹" + acc.getBalance();
    } catch (Exception e) {
        return "❌ Error: " + e.getMessage();
    }
}

public String withdraw(String accNo, String pin, double amount) {
    try {
        int pinInt = Integer.parseInt(pin);
        Account acc = DatabaseHelper.getAccount(accNo, pinInt);
        if (acc == null) return "❌ Invalid account or PIN.";
        if (acc.getBalance() < amount) return "❌ Insufficient balance!";

        acc.withdraw(amount);
        DatabaseHelper.updateBalance(accNo, acc.getBalance());
        DatabaseHelper.insertTransaction(new TransactionRecord(accNo, "Withdraw", amount));

        return "✅ Withdrawal successful! Balance: ₹" + acc.getBalance();
    } catch (Exception e) {
        return "❌ Error: " + e.getMessage();
    }
}

public String printSessionStatement(String accNo, String pin) {
    try {
        int pinInt = Integer.parseInt(pin);
        Account acc = DatabaseHelper.getAccount(accNo, pinInt);
        if (acc == null) return "❌ Invalid account or PIN.";

        List<TransactionRecord> trans = DatabaseHelper.getTransactions(accNo);
        StringBuilder sb = new StringBuilder();
        sb.append("\n---- Recent Transactions for Account ").append(accNo).append(" ----\n");
        for (TransactionRecord t : trans) {
            sb.append(t.getDateTime()).append(" | ")
              .append(t.getType()).append(" | ₹")
              .append(t.getAmount()).append("\n");
        }
        return sb.toString();
    } catch (Exception e) {
        return "❌ Error fetching transactions: " + e.getMessage();
    }
}

public String exportPDF(String accNo, String pin) {
    try {
        int pinInt = Integer.parseInt(pin);
        Account acc = DatabaseHelper.getAccount(accNo, pinInt);
        if (acc == null) return "❌ Invalid account or PIN.";

        String fileName = "Statement_" + accNo + ".pdf";
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(fileName));
        document.open();

        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Font subFont = new Font(Font.FontFamily.HELVETICA, 12);

        Paragraph title = new Paragraph("Bank Statement\n\n", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        document.add(new Paragraph("Account Holder: " + acc.getName(), subFont));
        document.add(new Paragraph("Account Number: " + acc.getAccountNumber(), subFont));
        document.add(new Paragraph("Generated on: " + new java.util.Date() + "\n\n", subFont));

        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);
        table.addCell("Date & Time");
        table.addCell("Transaction Type");
        table.addCell("Amount (₹)");

        for (TransactionRecord tr : DatabaseHelper.getTransactions(accNo)) {
            table.addCell(tr.getDateTime().toString());
            table.addCell(tr.getType());
            table.addCell(String.valueOf(tr.getAmount()));
        }

        document.add(table);
        document.add(new Paragraph("\nFinal Balance: ₹" + acc.getBalance(), subFont));
        document.close();

        return "✅ PDF saved: " + fileName;
    } catch (Exception e) {
        return "❌ Error exporting PDF: " + e.getMessage();
    }
}

public String closeAccount(String accNo, String pin) {
    try {
        int pinInt = Integer.parseInt(pin);
        DatabaseHelper.deleteAccount(accNo, pinInt);
        return "✅ Account " + accNo + " closed successfully.";
    } catch (Exception e) {
        return "❌ Error closing account: " + e.getMessage();
    }
}


}
