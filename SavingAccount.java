import java.sql.*;

//  SAVING ACCOUNT
public class SavingAccount extends BankAccount {

    private double balance;
    private String accNo;

    static int branchNo = 0;
    final String BRANCH_CODE = "SAVING-ACC_";

    // Constructor for new accounts
    public SavingAccount(String cnicNo, String name, String phoneNo, double balance) {
        super(cnicNo, name, phoneNo);
        this.balance = balance;
        accNo = BRANCH_CODE + (branchNo++);
    }

    // Constructor used when loading from DB (account number already known)
    public SavingAccount(String cnicNo, String name, String phoneNo, double balance, String accNo) {
        super(cnicNo, name, phoneNo);
        this.balance = balance;
        this.accNo   = accNo;
    }

    @Override public String getAccountNumber() { return accNo; }
    @Override public double getBalance()        { return balance; }

    @Override
    public void deposit(double amount) throws BankingException, SQLException {
        if (amount <= 0)
            throw BankingException.invalidAmount("Deposit amount must be greater than 0.");
        balance += amount;
        updateBalanceInDB();
        addTransaction("Deposited: " + amount + " | Balance: " + balance);
        System.out.println("Amount Deposited Successfully!");
    }

    @Override
    public void withdraw(double amount) throws BankingException, SQLException {
        if (amount <= 0)
            throw BankingException.invalidAmount("Withdrawal amount must be greater than 0.");
        if (amount > balance)
            throw BankingException.insufficientBalance("Insufficient balance! Available: " + balance);
        balance -= amount;
        updateBalanceInDB();
        addTransaction("Withdrawal: " + amount + " | Balance: " + balance);
        System.out.println("Amount Withdrawn Successfully!");
    }

    private void updateBalanceInDB() throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setDouble(1, balance);
            ps.setString(2, accNo);
            ps.executeUpdate();
        }
    }
}
