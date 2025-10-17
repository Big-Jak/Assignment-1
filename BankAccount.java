public class Main {
    public static void main(String[] args) {
        // Creates a current account and a savings account
        BankAccount current = new BankAccount(AccountType.CURRENT, "C-1001");
        BankAccount savings = new BankAccount(AccountType.SAVINGS, "S-2001", 500.0);
        // Show initial states
        System.out.println("Initial balances:");
        System.out.println("Current balance : "+ current.getAccountID()+" -"+ current.getBalance());
        System.out.println("Savings balance: "+ savings.getAccountID()+" -"+ savings.getBalance());
        System.out.println("");
        // Depositing money into the current and savings account
        current.deposit(200.0);
        savings.deposit(100.0);
        System.out.println("");  //For formatting purposes
        System.out.println("After deposits:");
        System.out.println("Current: "+ current.getBalance());
        System.out.println("Savings: "+ savings.getBalance());
        System.out.println("");
        System.out.println("Withdrawals:");
        System.out.println("Savings withdraw 50: " + savings.withdraw(50.0)); // To withdraw money from the savings account
        System.out.println("Savings withdraw 50: " + savings.withdraw(50.0)); // Second withdrawal from the savings account
        System.out.println("Savings withdraw 10: " + savings.withdraw(10.0)); //When withdrawal cannot be done
        System.out.println("Current withdraw 150: " + current.withdraw(150.0)); // should succeed
        System.out.println("Current withdraw 1000 (too much): " + current.withdraw(1000.0)); // insufficient balance
        System.out.println();
        
        System.out.println("Transfer test:");
        boolean t1 = savings.transfer(true, current, 50.0); // transferTo true: withdraw from savings, deposit to current
        System.out.println("Transfer (savings -> current) of 50.0 successful? " + t1);
        System.out.println();
        // Monthly maintenance on both accounts
        System.out.println("Performing monthly maintenance:");
        savings.performMonthlyMaintenance();
        current.performMonthlyMaintenance();
        System.out.println();
        System.out.println("Final balances:");
        System.out.println("Current: "+ current.getBalance());
        System.out.println("Savings: "+ savings.getBalance());
    }
}
// The enumeration for the account type
enum AccountType {
    CURRENT,
    SAVINGS
}
class BankAccount {
    public static final double CURRENT_ACCT_MIN_BALANCE = 0.0;        // example: no minimum for current
    public static final double SAVINGS_ACCT_MIN_BALANCE = 100.0;      // example minimum for savings
    public static final double SAVINGS_ACCT_INTEREST_RATE = 0.03;     // A 3% annual interest
    public static final double CURRENT_ACCT_MAINTENANCE_FEE = 5.0;    // monthly fee for current acct
    public static final int    SAVINGS_WITHDRAWAL_LIMIT = 2;          // allowed withdrawals per month for savings
    private AccountType acctType;
    private String acctID;
    private double balance;
    private int numWithdrawals;   // number of withdrawals this month
    private boolean inTheRed;     // If the balance < the withdrawal
    private double minBalance;
    private double interestRate;  // Yearly interest rate
    private double maintenanceFee;
    private int withdrawalLimit;  // -1 means no limit
    public BankAccount(AccountType type, String id) {
        this(type, id, 0.0); 
    }
    public BankAccount(AccountType type, String id, double openingBalance) {
        this.acctType = type;
        this.acctID = id;
        this.balance = openingBalance;
        this.numWithdrawals = 0;
        this.inTheRed = false;
        // Set account to defaults
        if (type == AccountType.CURRENT) {
            this.minBalance = CURRENT_ACCT_MIN_BALANCE;
            this.interestRate = 0.0; // current accounts does not earn interest
            this.maintenanceFee = CURRENT_ACCT_MAINTENANCE_FEE;
            this.withdrawalLimit = -1; // no limit
        } else { // SAVINGS
            this.minBalance = SAVINGS_ACCT_MIN_BALANCE;
            this.interestRate = SAVINGS_ACCT_INTEREST_RATE;
            this.maintenanceFee = 0.0; // savings accounts do not have maintenance fee 
            this.withdrawalLimit = SAVINGS_WITHDRAWAL_LIMIT;
        }
    }
    public double getBalance() {
        return this.balance;
    }
    public AccountType getAccountType() {
        return this.acctType;
    }
    public String getAccountID() {
        return this.acctID;
    }
    public double getMinBalance() {
        return this.minBalance;
    }
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Sorry, could not perform withdrawal: Amount must be positive.");
            return false;
        }
        if (this.withdrawalLimit != -1 && this.numWithdrawals >= this.withdrawalLimit) {
            System.out.println("Sorry, could not perform withdrawal: Withdrawal limit exceeded.");
            return false;
        }
        if (this.balance < amount) {
            System.out.println("Sorry, could not perform withdrawal: Insufficient balance.");
            return false;
        }
        this.balance -= amount;
        this.numWithdrawals++;
        // Update inTheRed 
        this.inTheRed = (this.balance < this.minBalance);
        System.out.println("Withdrawal successful.New balance: "+ amount+ this.balance);
        return true;
    }
    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Deposit amount must be positive.");
            return;
        }
        this.balance += amount;
        this.inTheRed = (this.balance < this.minBalance);
        System.out.println("Deposit successful. New balance: "+this.balance);
    }
    public void performMonthlyMaintenance() {
        // monthly interest = balance * (annualRate / 12)
        double earnedInterest = 0.0;
        if (this.interestRate > 0 && this.balance > 0) {
            earnedInterest = this.balance * (this.interestRate / 12.0);
            this.balance += earnedInterest;
        }
        // subtract maintenance fee 
        double fee = this.maintenanceFee;
        if (fee > 0) {
            this.balance -= fee;
        }
        // determine if in the red
        this.inTheRed = (this.balance < this.minBalance);
        // reset number of withdrawals for next month
        this.numWithdrawals = 0;
        // Print summary 
        System.out.println("Earned interest: "+ earnedInterest);
        System.out.println("Maintenance fee: "+ fee);
        System.out.println("New balance: "+ this.balance);
        if (this.inTheRed) {
            System.out.println("WARNING: This account is in the red!");
        }
    }
    public boolean transfer(boolean transferTo, BankAccount otherAccount, double amount) {
        if (amount <= 0) {//To make sure the person has money in the account
            System.out.println("Transfer amount must be positive.");
            return false;
        }
        if (transferTo) {
            // withdrawing from this account to another
            boolean success = this.withdraw(amount);
            if (!success) {
            // withdrawal failed 
                return false;
            }
            otherAccount.deposit(amount);
            return true;
        } else {
            // withdraw from other, deposit into this
            boolean success = otherAccount.withdraw(amount);
            if (!success) {//withdrawal succeeded
                return false;
            }
            this.deposit(amount);
            return true;
        }
    }
}