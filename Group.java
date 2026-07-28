import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a group of users sharing expenses (e.g. a trip or a flat).
 */
public class Group {
    private String groupName;
    private Map<String, User> members;   // name -> User (unique by name)
    private List<Expense> expenses;

    public Group(String groupName) {
        this.groupName = groupName;
        this.members = new LinkedHashMap<>();
        this.expenses = new ArrayList<>();
    }

    public String getGroupName() {
        return groupName;
    }

    public User addMember(String name) {
        return members.computeIfAbsent(name, User::new);
    }

    public User getMember(String name) {
        return members.get(name);
    }

    public List<User> getMembers() {
        return new ArrayList<>(members.values());
    }

    public List<Expense> getExpenses() {
        return expenses;
    }

    /**
     * Adds an expense and updates every involved user's running balance.
     * paidBy gets credited the full amount; each participant gets debited their share.
     */
    public void addExpense(Expense expense) {
        expenses.add(expense);

        // Payer is credited the full amount (others owe them)
        expense.getPaidBy().addToBalance(expense.getAmount());

        // Each participant (including payer, if included in split) is debited their share
        for (Map.Entry<User, Double> entry : expense.getSplitDetails().entrySet()) {
            entry.getKey().addToBalance(-entry.getValue());
        }
    }

    public void printBalances() {
        System.out.println("\n----- Current Balances (" + groupName + ") -----");
        for (User u : members.values()) {
            double bal = u.getBalance();
            if (bal > 0.001) {
                System.out.printf("%-10s should RECEIVE Rs.%.2f%n", u.getName(), bal);
            } else if (bal < -0.001) {
                System.out.printf("%-10s should PAY     Rs.%.2f%n", u.getName(), -bal);
            } else {
                System.out.printf("%-10s is SETTLED UP%n", u.getName());
            }
        }
    }

    public void printExpenseHistory() {
        System.out.println("\n----- Expense History (" + groupName + ") -----");
        if (expenses.isEmpty()) {
            System.out.println("No expenses recorded yet.");
            return;
        }
        for (Expense e : expenses) {
            System.out.print(e);
        }
    }
}
