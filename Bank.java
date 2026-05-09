import java.sql.*;
import java.util.Scanner;

//  BANK  (Menu / UI)
public class Bank {

    public static void bank() {
        System.out.println("\n***** Welcome to the IBA Bank *****");

        // Load existing accounts from DB
        BankManager.loadFromDB();

        Scanner input = new Scanner(System.in);
        int choice = 0;

        do {
            try {
                System.out.println("\n===== IBA BANK MENU =====");
                System.out.println("1. Create Account");
                System.out.println("2. Deposit");
                System.out.println("3. Withdraw");
                System.out.println("4. Check Balance");
                System.out.println("5. Transfer");
                System.out.println("6. Account Detail");
                System.out.println("7. Search Account");
                System.out.println("8. Show History");
                System.out.println("9. Exit");
                System.out.print("\nPlease Enter your Choice (1-9): ");

                if (!input.hasNextInt()) {
                    input.next(); // consume bad token
                    throw BankingException.invalidInput("Please enter a number between 1 and 9.");
                }
                choice = input.nextInt();

                switch (choice) {

                    // ──> 1. CREATE ACCOUNT
                    case 1: {
                        System.out.println("Which account do you want to create:");
                        System.out.println(" 1. Saving Account");
                        System.out.println(" 2. Current Account");
                        System.out.print("Please Enter your Choice: ");

                        if (!input.hasNextInt()) { input.next(); throw BankingException.invalidInput("Invalid choice."); }
                        int choose = input.nextInt();
                        input.nextLine(); // flush buffer

                        System.out.print("Enter Your Name: ");
                        String name = input.nextLine().trim();
                        if (name.isEmpty()) throw BankingException.invalidInput("Name cannot be empty.");

                        String cnicNo;
                        while (true) {
                            System.out.print("Enter your CNIC (13 digits, no dashes): ");
                            cnicNo = input.nextLine().trim();
                            if (cnicNo.length() == 13 && cnicNo.matches("\\d+")) break;
                            System.out.println("Invalid CNIC! Must be exactly 13 digits.");
                        }

                        String phoneNo;
                        while (true) {
                            System.out.print("Enter your Phone no (03xxxxxxxxx or +923xxxxxxxxx): ");
                            phoneNo = input.nextLine().trim();
                            if ((phoneNo.length() == 11 && phoneNo.startsWith("03") && phoneNo.matches("\\d+")) ||
                                (phoneNo.length() == 13 && phoneNo.startsWith("+923") && phoneNo.substring(1).matches("\\d+")))
                                break;
                            System.out.println("Invalid Phone No!");
                        }

                        double balance;
                        while (true) {
                            System.out.print("Enter opening balance (minimum 100 Rs): ");
                            if (!input.hasNextDouble()) { input.next(); System.out.println("Enter a valid number!"); continue; }
                            balance = input.nextDouble();
                            input.nextLine();
                            if (balance >= 100) break;
                            System.out.println("Minimum balance is 100 Rs!");
                        }

                        if (choose == 1) {
                            if (BankManager.isAlreadyHaveSavingAcc(cnicNo))
                                throw BankingException.accountAlreadyExists("Saving account already exists for CNIC: " + cnicNo);
                            if (BankManager.savingCount >= BankManager.savingAcc.length)
                                throw new RuntimeException("Saving account limit reached!");

                            BankAccount acc = new SavingAccount(cnicNo, name, phoneNo, balance);
                            BankManager.savingAcc[BankManager.savingCount++] = acc;
                            BankManager.saveAccountToDB(acc, "SAVING");
                            System.out.println("Saving Account Created! Account No: " + acc.getAccountNumber());

                        } else if (choose == 2) {
                            if (BankManager.isAlreadyHaveCurrentAcc(cnicNo))
                                throw BankingException.accountAlreadyExists("Current account already exists for CNIC: " + cnicNo);
                            if (BankManager.currentCount >= BankManager.currentAcc.length)
                                throw new RuntimeException("Current account limit reached!");

                            BankAccount acc = new CurrentAccount(cnicNo, name, phoneNo, balance);
                            BankManager.currentAcc[BankManager.currentCount++] = acc;
                            BankManager.saveAccountToDB(acc, "CURRENT");
                            System.out.println("Current Account Created! Account No: " + acc.getAccountNumber());

                        } else {
                            throw BankingException.invalidInput("Invalid account type choice.");
                        }
                        break;
                    }

                    // ──> 2. DEPOSIT
                    case 2: {
                        input.nextLine();
                        System.out.print("Enter CNIC: ");
                        String cnic = input.nextLine().trim();

                        System.out.println("Select Account Type: 1. Saving  2. Current");
                        if (!input.hasNextInt()) { input.next(); throw BankingException.invalidInput("Invalid type."); }
                        int type = input.nextInt();

                        BankAccount acc = BankManager.findAccount(cnic, type);
                        if (acc == null) throw BankingException.accountNotFound("Account not found for CNIC: " + cnic);

                        System.out.print("Enter amount to deposit: ");
                        if (!input.hasNextDouble()) { input.next(); throw BankingException.invalidAmount("Invalid amount."); }
                        double amount = input.nextDouble();

                        acc.deposit(amount);
                        System.out.println("New Balance: " + acc.getBalance());
                        break;
                    }

                    // ──> 3. WITHDRAW
                    case 3: {
                        input.nextLine();
                        System.out.print("Enter CNIC: ");
                        String cnic = input.nextLine().trim();

                        System.out.println("Select Account Type: 1. Saving  2. Current");
                        if (!input.hasNextInt()) { input.next(); throw BankingException.invalidInput("Invalid type."); }
                        int type = input.nextInt();

                        BankAccount acc = BankManager.findAccount(cnic, type);
                        if (acc == null) throw BankingException.accountNotFound("Account not found for CNIC: " + cnic);

                        System.out.print("Enter amount to withdraw: ");
                        if (!input.hasNextDouble()) { input.next(); throw BankingException.invalidAmount("Invalid amount."); }
                        double amount = input.nextDouble();

                        acc.withdraw(amount);
                        System.out.println("New Balance: " + acc.getBalance());
                        break;
                    }

                    // ──> 4. CHECK BALANCE
                    case 4: {
                        input.nextLine();
                        System.out.print("Enter CNIC: ");
                        String cnic = input.nextLine().trim();

                        System.out.println("Select Account Type: 1. Saving  2. Current");
                        if (!input.hasNextInt()) { input.next(); throw BankingException.invalidInput("Invalid type."); }
                        int type = input.nextInt();

                        BankAccount acc = BankManager.findAccount(cnic, type);
                        if (acc == null) throw BankingException.accountNotFound("Account not found for CNIC: " + cnic);

                        System.out.println("Current Balance: Rs " + acc.getBalance());
                        break;
                    }

                    // ──> 5. TRANSFER
                    case 5: {
                        input.nextLine();
                        System.out.print("Enter YOUR Account Number: ");
                        String fromAccNo = input.nextLine().trim();

                        BankAccount fromAcc = BankManager.findAccountByAccNo(fromAccNo);
                        if (fromAcc == null) throw BankingException.accountNotFound("Your account not found: " + fromAccNo);

                        System.out.print("Enter RECEIVER Account Number: ");
                        String toAccNo = input.nextLine().trim();

                        BankAccount toAcc = BankManager.findAccountByAccNo(toAccNo);
                        if (toAcc == null) throw BankingException.accountNotFound("Receiver account not found: " + toAccNo);

                        System.out.print("Enter amount to transfer: ");
                        if (!input.hasNextDouble()) { input.next(); throw BankingException.invalidAmount("Invalid amount."); }
                        double amount = input.nextDouble();

                        if (amount < 5)
                            throw BankingException.invalidAmount("Minimum transfer amount is Rs 5.");
                        if (fromAcc.getBalance() < amount)
                            throw BankingException.insufficientBalance("Insufficient balance! Available: " + fromAcc.getBalance());

                        fromAcc.withdraw(amount);
                        toAcc.deposit(amount);
                        fromAcc.addTransaction("Transferred: " + amount + " to " + toAccNo);
                        toAcc.addTransaction("Received: " + amount + " from " + fromAccNo);

                        System.out.println("Transfer Successful!");
                        break;
                    }

                    // ──> 6. ACCOUNT DETAIL
                    case 6: {
                        input.nextLine();
                        System.out.print("Enter CNIC: ");
                        String cnic = input.nextLine().trim();

                        System.out.println("Select Account Type: 1. Saving  2. Current");
                        if (!input.hasNextInt()) { input.next(); throw BankingException.invalidInput("Invalid type."); }
                        int type = input.nextInt();

                        BankAccount acc = BankManager.findAccount(cnic, type);
                        if (acc == null) throw BankingException.accountNotFound("Account not found for CNIC: " + cnic);

                        printAccount(acc);
                        break;
                    }

                    // ──> 7. SEARCH ACCOUNT
					case 7: {
						System.out.println("\n===== SEARCH MENU =====");
						System.out.print("Enter Account Number: ");
						input.nextLine();
						String accNoSearch = input.nextLine().trim();

						if (accNoSearch.isEmpty())
							throw BankingException.invalidInput("Account number cannot be empty.");

						BankAccount acc = BankManager.findAccountByAccNo(accNoSearch);

						if (acc == null)
							throw BankingException.accountNotFound("Account not found: " + accNoSearch);

						if (accNoSearch.startsWith("SAVING"))
							System.out.println("\n[Saving Account Found]");
						else
							System.out.println("\n[Current Account Found]");

						printAccount(acc);

						break;
					}

                    // ──> 8. SHOW HISTORY
                    case 8: {
                        input.nextLine();
                        System.out.print("Enter CNIC: ");
                        String cnic = input.nextLine().trim();

                        System.out.println("Select Account Type: 1. Saving  2. Current");
                        if (!input.hasNextInt()) { input.next(); throw BankingException.invalidInput("Invalid type."); }
                        int type = input.nextInt();

                        BankAccount acc = BankManager.findAccount(cnic, type);
                        if (acc == null) throw BankingException.accountNotFound("Account not found for CNIC: " + cnic);

                        System.out.println("\n===== TRANSACTION HISTORY =====");
                        acc.getTransactionHistory();
                        break;
                    }

                    // ──> 9. EXIT
                    case 9:
                        System.out.println("Exiting...");
                        System.out.println("Thank you for visiting IBA Bank.");
                        DBConnection.closeConnection();
                        break;

                    default:
                        System.out.println("Invalid choice! Please enter 1 to 9.");
                }

            } catch (BankingException e) {
                // Single catch handles all banking errors (replaces 5 individual catches)
                System.out.println("\n[ERROR] " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("\n[DATABASE ERROR] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("\n[UNEXPECTED ERROR] " + e.getMessage());
            }

        } while (choice != 9);
    }

    public static void printAccount(BankAccount acc) {
        System.out.println("\n----- Account Details -----");
        System.out.println("Name           : " + acc.getName());
        System.out.println("CNIC           : " + acc.getCnic());
        System.out.println("Phone          : " + acc.getPhoneNo());
        System.out.println("Account Number : " + acc.getAccountNumber());
        System.out.println("Balance        : Rs " + acc.getBalance());
        System.out.println("---------------------------");
    }
}
