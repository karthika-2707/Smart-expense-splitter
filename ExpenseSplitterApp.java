import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Smart Expense Splitter - Console Application
 * -----------------------------------------------
 * A Splitwise-style mini project that:
 *   1. Manages a group of members
 *   2. Records expenses with Equal / Exact / Percentage splits
 *   3. Tracks running balances per member
 *   4. Computes the minimum number of transactions to settle all debts
 *      using a greedy debt-simplification algorithm (see SettlementEngine.java)
 */
public class ExpenseSplitterApp {

    private static Scanner sc = new Scanner(System.in);
    private static Group group;

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   SMART EXPENSE SPLITTER - MINI PROJECT ");
        System.out.println("=========================================");

        System.out.print("Enter group name (e.g. Goa Trip): ");
        String groupName = sc.nextLine().trim();
        group = new Group(groupName.isEmpty() ? "My Group" : groupName);

        setupMembers();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    addExpenseFlow();
                    break;
                case "2":
                    group.printBalances();
                    break;
                case "3":
                    SettlementEngine.printSettlementPlan(group);
                    break;
                case "4":
                    group.printExpenseHistory();
                    break;
                case "5":
                    addMemberFlow();
                    break;
                case "0":
                    running = false;
                    System.out.println("Thanks for using Smart Expense Splitter. Bye!");
                    break;
                default:
                    System.out.println("Invalid choice, try again.");
            }
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n----------- MENU -----------");
        System.out.println("1. Add Expense");
        System.out.println("2. View Balances");
        System.out.println("3. View Optimal Settlement Plan");
        System.out.println("4. View Expense History");
        System.out.println("5. Add New Member");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void setupMembers() {
        System.out.print("How many members in the group? ");
        int n = readInt();
        for (int i = 1; i <= n; i++) {
            System.out.print("Enter name of member " + i + ": ");
            String name = sc.nextLine().trim();
            group.addMember(name);
        }
    }

    private static void addMemberFlow() {
        System.out.print("Enter new member name: ");
        String name = sc.nextLine().trim();
        group.addMember(name);
        System.out.println(name + " added to group.");
    }

    private static void addExpenseFlow() {
        List<User> members = group.getMembers();
        if (members.isEmpty()) {
            System.out.println("No members in group yet!");
            return;
        }

        System.out.print("Expense description (e.g. Dinner): ");
        String desc = sc.nextLine().trim();

        System.out.print("Total amount: Rs.");
        double amount = readDouble();

        System.out.println("Who paid? Options: " + members);
        String payerName = sc.nextLine().trim();
        User payer = group.getMember(payerName);
        if (payer == null) {
            System.out.println("Unknown member, cancelling expense.");
            return;
        }

        System.out.println("Split type: 1) Equal  2) Exact  3) Percentage");
        String splitChoice = sc.nextLine().trim();

        System.out.println("Enter participants (comma separated), e.g. Karthika,Arjun,Divya");
        String[] namesArr = sc.nextLine().split(",");
        List<User> participants = new ArrayList<>();
        for (String nm : namesArr) {
            User u = group.getMember(nm.trim());
            if (u != null) participants.add(u);
        }
        if (participants.isEmpty()) {
            System.out.println("No valid participants entered, cancelling expense.");
            return;
        }

        Map<User, Double> splitDetails;
        Expense.SplitType type;

        switch (splitChoice) {
            case "2": // EXACT
                type = Expense.SplitType.EXACT;
                splitDetails = new LinkedHashMap<>();
                double runningTotal = 0;
                for (User u : participants) {
                    System.out.print("Exact amount owed by " + u.getName() + ": Rs.");
                    double amt = readDouble();
                    splitDetails.put(u, amt);
                    runningTotal += amt;
                }
                if (Math.abs(runningTotal - amount) > 0.5) {
                    System.out.printf("Warning: exact amounts (Rs.%.2f) don't match total (Rs.%.2f)%n",
                            runningTotal, amount);
                }
                break;

            case "3": // PERCENTAGE
                type = Expense.SplitType.PERCENTAGE;
                splitDetails = new LinkedHashMap<>();
                double totalPct = 0;
                for (User u : participants) {
                    System.out.print("Percentage share for " + u.getName() + " (%): ");
                    double pct = readDouble();
                    double amt = Math.round((amount * pct / 100.0) * 100.0) / 100.0;
                    splitDetails.put(u, amt);
                    totalPct += pct;
                }
                if (Math.abs(totalPct - 100.0) > 0.5) {
                    System.out.printf("Warning: percentages add up to %.1f%%, not 100%%%n", totalPct);
                }
                break;

            default: // EQUAL
                type = Expense.SplitType.EQUAL;
                splitDetails = Expense.buildEqualSplit(amount, participants);
                break;
        }

        Expense expense = new Expense(desc, amount, payer, type, splitDetails);
        group.addExpense(expense);
        System.out.println("Expense added successfully!");
    }

    private static int readInt() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    private static double readDouble() {
        while (true) {
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid amount: ");
            }
        }
    }
}
