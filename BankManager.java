import java.sql.*;

//  BANK MANAGER
public class BankManager {

    static BankAccount[] savingAcc  = new SavingAccount[100];
    static int savingCount  = 0;

    static BankAccount[] currentAcc = new CurrentAccount[100];
    static int currentCount = 0;

    // ──> Load all accounts from DB into memory
    public static void loadFromDB() {
        try {
            String sql = "SELECT * FROM accounts ORDER BY id ASC";
            Statement st = DBConnection.getConnection().createStatement();
            ResultSet rs = st.executeQuery(sql);

            int maxSavingNo  = -1;
            int maxCurrentNo = -1;

            while (rs.next()) {
                String cnic    = rs.getString("cnic");
                String name    = rs.getString("name");
                String phone   = rs.getString("phone");
                double balance = rs.getDouble("balance");
                String accNo   = rs.getString("account_number");
                String type    = rs.getString("account_type");

                if (type.equals("SAVING") && savingCount < savingAcc.length) {
                    savingAcc[savingCount++] = new SavingAccount(cnic, name, phone, balance, accNo);
                    try {
                        int num = Integer.parseInt(accNo.replace("SAVING-ACC_", ""));
                        if (num > maxSavingNo) maxSavingNo = num;
                    } catch (NumberFormatException ignored) {}

                } else if (type.equals("CURRENT") && currentCount < currentAcc.length) {
                    currentAcc[currentCount++] = new CurrentAccount(cnic, name, phone, balance, accNo);
                    try {
                        int num = Integer.parseInt(accNo.replace("CURRENT-ACC_", ""));
                        if (num > maxCurrentNo) maxCurrentNo = num;
                    } catch (NumberFormatException ignored) {}
                }
            }

            // Sync static counters so new accounts get unique numbers
            if (maxSavingNo  >= 0) SavingAccount.branchNo  = maxSavingNo  + 1;
            if (maxCurrentNo >= 0) CurrentAccount.branchNo = maxCurrentNo + 1;

            System.out.println("Accounts loaded from database successfully.");
        } catch (SQLException e) {
            System.out.println("Could not load accounts from DB: " + e.getMessage());
        }
    }

    // ──> Save new account to DB
    public static void saveAccountToDB(BankAccount acc, String type) throws SQLException {
        String sql = "INSERT INTO accounts (cnic, name, phone, balance, account_number, account_type) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, acc.getCnic());
            ps.setString(2, acc.getName());
            ps.setString(3, acc.getPhoneNo());
            ps.setDouble(4, acc.getBalance());
            ps.setString(5, acc.getAccountNumber());
            ps.setString(6, type);
            ps.executeUpdate();
        }
    }

    public static boolean isAlreadyHaveSavingAcc(String cnicNo) {
        for (int i = 0; i < savingCount; i++)
            if (savingAcc[i].getCnic().equals(cnicNo)) return true;
        return false;
    }

    public static boolean isAlreadyHaveCurrentAcc(String cnicNo) {
        for (int i = 0; i < currentCount; i++)
            if (currentAcc[i].getCnic().equals(cnicNo)) return true;
        return false;
    }

    public static BankAccount findAccount(String cnicNo, int type) {
        if (type == 1) {
            for (int i = 0; i < savingCount; i++)
                if (savingAcc[i].getCnic().equals(cnicNo)) return savingAcc[i];
        } else if (type == 2) {
            for (int i = 0; i < currentCount; i++)
                if (currentAcc[i].getCnic().equals(cnicNo)) return currentAcc[i];
        }
        return null;
    }

    public static BankAccount findAccountByAccNo(String accNo) {
        for (int i = 0; i < savingCount; i++)
            if (savingAcc[i].getAccountNumber().equals(accNo)) return savingAcc[i];
        for (int i = 0; i < currentCount; i++)
            if (currentAcc[i].getAccountNumber().equals(accNo)) return currentAcc[i];
        return null;
    }
}
