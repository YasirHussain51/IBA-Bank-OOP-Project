import java.sql.*;

//  ABSTRACT BANK ACCOUNT
public abstract class BankAccount {

    private String cnicNo;
    private String name;
    private String phoneNo;

    public BankAccount(String cnicNo, String name, String phoneNo) {
        this.cnicNo  = cnicNo;
        this.name    = name;
        this.phoneNo = phoneNo;
    }

    // ──> Transaction history (in memory circular buffer)
    protected String[] history = new String[10];
    protected int index = 0;
    protected int count = 0;

    protected void addTransaction(String record) {
        history[index] = record;
        index = (index + 1) % 10;
        if (count < 10) count++;

        try {
            saveTransactionToDB(record);
        } catch (SQLException e) {
            System.out.println("Warning: Could not save transaction to DB: " + e.getMessage());
        }
    }

    private void saveTransactionToDB(String record) throws SQLException {
        String sql = "INSERT INTO transactions (account_number, description) VALUES (?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, getAccountNumber());
            ps.setString(2, record);
            ps.executeUpdate();
        }
    }

    public void getTransactionHistory() {
        try {
            String sql = "SELECT description, created_at FROM transactions WHERE account_number = ? ORDER BY created_at DESC LIMIT 10";
            try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
                ps.setString(1, getAccountNumber());
                ResultSet rs = ps.executeQuery();
                boolean found = false;
                while (rs.next()) {
                    System.out.println(rs.getString("created_at") + " | " + rs.getString("description"));
                    found = true;
                }
                if (!found) System.out.println("No transaction history found.");
            }
        } catch (SQLException e) {
            System.out.println("DB error, showing in-memory history: " + e.getMessage());
            for (int i = 0; i < count; i++) {
                int pos = (index - count + i + 10) % 10;
                System.out.println(history[pos]);
            }
        }
    }

    // Getters
    public String getCnic()    { return cnicNo; }
    public String getName()    { return name; }
    public String getPhoneNo() { return phoneNo; }

    // Abstract Methods  (now throw BankingException instead of individual exception classes)
    public abstract String getAccountNumber();
    public abstract double getBalance();
    public abstract void deposit(double amount)  throws BankingException, SQLException;
    public abstract void withdraw(double amount) throws BankingException, SQLException;
}
