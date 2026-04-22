package com.debugdemo.advanced;

/**
 * DEMO: Watch Points (Field Breakpoints)
 *
 * A Watch Point is a breakpoint on a FIELD, not a line. The debugger pauses
 * whenever the field is read or written, regardless of which method does it.
 *
 * Steps:
 * 1. Click the gutter next to the "balance" field declaration → diamond icon appears
 * 2. Right-click the watch point → configure:
 *    - "Field access" → break when the field is READ
 *    - "Field modification" → break when the field is WRITTEN
 *    - Or both
 * 3. Add a condition: e.g., balance < 0  (stop only on overdraft)
 * 4. Run the demo — the debugger pauses every time balance changes
 * 5. The stack trace shows WHICH method modified the field
 *
 * This is invaluable when:
 * - A field has an unexpected value and you don't know who set it
 * - Multiple code paths modify the same field
 * - You're debugging a legacy codebase with no clear ownership of state
 *
 * In IntelliJ: click field line gutter (diamond), or Run → View Breakpoints → + → Field Watchpoint
 */
public class WatchPointDemo {

    private double balance = 1000.00;  // <-- Set a WATCH POINT here (click gutter → diamond)
    private String lastOperation = "INIT";

    public static void main(String[] args) {
        WatchPointDemo account = new WatchPointDemo();
        System.out.println("Initial balance: " + account.balance);

        account.deposit(500);
        account.withdraw(200);
        account.applyInterest(0.05);
        account.withdraw(1500);       // triggers overdraft
        account.applyFee(35.00);
        account.deposit(100);

        System.out.println("Final balance: " + account.balance);
        System.out.println("Last operation: " + account.lastOperation);
    }

    void deposit(double amount) {
        balance += amount;
        lastOperation = "DEPOSIT " + amount;
        System.out.printf("  Deposit  $%.2f → balance: $%.2f%n", amount, balance);
    }

    void withdraw(double amount) {
        balance -= amount;  // No overdraft protection — intentional for the demo
        lastOperation = "WITHDRAW " + amount;
        System.out.printf("  Withdraw $%.2f → balance: $%.2f%n", amount, balance);
    }

    void applyInterest(double rate) {
        double interest = balance * rate;
        balance += interest;
        lastOperation = "INTEREST " + rate;
        System.out.printf("  Interest %.0f%% → +$%.2f → balance: $%.2f%n", rate * 100, interest, balance);
    }

    void applyFee(double fee) {
        balance -= fee;
        lastOperation = "FEE " + fee;
        System.out.printf("  Fee      $%.2f → balance: $%.2f%n", fee, balance);
    }
}
