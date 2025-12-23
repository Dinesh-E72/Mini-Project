import javax.swing.*;
import java.awt.*;

public class BankUI extends JFrame {
private JTextArea outputArea;
private BankService bank;

public BankUI() {
    bank = new BankService();

    setTitle("🏦  Bank Account Management ");
    setSize(900, 600);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLocationRelativeTo(null);
    setLayout(new BorderLayout());

    try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception ignored) {}

    JPanel menuPanel = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(0, 0, new Color(25, 118, 210),
                                                 0, getHeight(), new Color(13, 71, 161));
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    };
    menuPanel.setLayout(new GridLayout(8, 1, 15, 15));
    menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

    outputArea = new JTextArea();
    outputArea.setEditable(false);
    outputArea.setFont(new Font("Consolas", Font.PLAIN, 14));
    outputArea.setForeground(Color.WHITE);
    outputArea.setBackground(new Color(40, 40, 40));
    JScrollPane scrollPane = new JScrollPane(outputArea);
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(25, 118, 210), 2));

    String[][] buttons = {
        {"1. Create Account", "➕"},
        {"2. Deposit", "💰"},
        {"3. Withdraw", "💸"},
        {"4. Print Statement (Current Session)", "📄"},
        {"5. Export Full Transaction History (PDF)", "🧾"},
        //{"6. Close Account", "❌"},   
         {"6. Exit", "🚪"}
    };

    for (String[] info : buttons) {
        JButton btn = new JButton(info[1] + "  " + info[0]);
        styleButton(btn);
        btn.addActionListener(e -> handleAction(info[0]));
        menuPanel.add(btn);
    }

    add(menuPanel, BorderLayout.WEST);
    add(scrollPane, BorderLayout.CENTER);
    appendOutput("? Database initialized successfully!");
}

private void styleButton(JButton btn) {
    btn.setBackground(new Color(240, 240, 240));
    btn.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 15));
    btn.setFocusPainted(false);
    btn.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btn.setOpaque(true);
    btn.setForeground(Color.DARK_GRAY);

    btn.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            btn.setBackground(new Color(220, 220, 255));
        }
        public void mouseExited(java.awt.event.MouseEvent evt) {
            btn.setBackground(new Color(240, 240, 240));
        }
    });
}

private void handleAction(String action) {
    switch (action) {
        case "1. Create Account": createAccount(); break;
        case "2. Deposit": deposit(); break;
        case "3. Withdraw": withdraw(); break;
        case "4. Print Statement (Current Session)": printStatement(); break;
        case "5. Export Full Transaction History (PDF)": exportPDF(); break;
       // case "6. Close Account": closeAccount(); break;
        case "6. Exit": System.exit(0); break;
    }
}

private void createAccount() {
    String name = JOptionPane.showInputDialog(this, "Enter your name:");
    if (name == null || name.isEmpty()) return;

    String pin = JOptionPane.showInputDialog(this, "Set a 4-digit PIN:");
    if (pin == null || pin.length() != 4) {
        JOptionPane.showMessageDialog(this, "PIN must be 4 digits.");
        return;
    }

    String depositStr = JOptionPane.showInputDialog(this, "Initial deposit:");
    try {
        double amount = Double.parseDouble(depositStr);
        String accNo = bank.createAccount(name, pin, amount);
        appendOutput("? Account created successfully!\nYour Account Number: " + accNo);
        JOptionPane.showMessageDialog(this, "✅ Account created successfully!\nYour Account Number: " + accNo);
    } catch (Exception e) {
        appendOutput("Error: " + e.getMessage());
    }
}

private void deposit() {
    String accNo = JOptionPane.showInputDialog(this, "Account Number:");
    String pin = JOptionPane.showInputDialog(this, "PIN:");
    String amountStr = JOptionPane.showInputDialog(this, "Amount to deposit:");
    try {
        double amount = Double.parseDouble(amountStr);
        String result = bank.deposit(accNo, pin, amount);
        appendOutput(result);
    } catch (Exception e) {
        appendOutput("Error: " + e.getMessage());
    }
}

private void withdraw() {
    String accNo = JOptionPane.showInputDialog(this, "Account Number:");
    String pin = JOptionPane.showInputDialog(this, "PIN:");
    String amountStr = JOptionPane.showInputDialog(this, "Amount to withdraw:");
    try {
        double amount = Double.parseDouble(amountStr);
        String result = bank.withdraw(accNo, pin, amount);
        appendOutput(result);
    } catch (Exception e) {
        appendOutput("Error: " + e.getMessage());
    }
}

private void printStatement() {
    String accNo = JOptionPane.showInputDialog(this, "Enter Account Number for session statement:");
    String pin = JOptionPane.showInputDialog(this, "Enter PIN:");
    try {
        String statement = bank.printSessionStatement(accNo, pin);
        appendOutput(statement);
    } catch (Exception e) {
        appendOutput("Error: " + e.getMessage());
    }
}

private void exportPDF() {
    String accNo = JOptionPane.showInputDialog(this, "Enter Account Number:");
    String pin = JOptionPane.showInputDialog(this, "Enter PIN:");
    try {
        String msg = bank.exportPDF(accNo, pin);
        appendOutput(msg);
    } catch (Exception e) {
        appendOutput("Error: " + e.getMessage());
    }
}

private void closeAccount() {
    String accNo = JOptionPane.showInputDialog(this, "Enter Account Number:");
    String pin = JOptionPane.showInputDialog(this, "Enter PIN:");
    try {
        String msg = bank.closeAccount(accNo, pin);
        appendOutput(msg);
    } catch (Exception e) {
        appendOutput("Error: " + e.getMessage());
    }
}

private void appendOutput(String msg) {
    outputArea.append(msg + "\n");
}

public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new BankUI().setVisible(true));
}


}
