import java.util.List;
import java.util.Map;

/**
 * Represents one expense: who paid, how much, and how it is split
 * among participants.
 */
public class Expense {

    public enum SplitType {
        EQUAL,
        EXACT,
        PERCENTAGE
    }

    private String description;
    private double amount;
    private User paidBy;
    private SplitType splitType;
    private Map<User, Double> splitDetails; // user -> amount owed by that user (share of this expense)

    public Expense(String description, double amount, User paidBy,
                   SplitType splitType, Map<User, Double> splitDetails) {
        this.description = description;
        this.amount = amount;
        this.paidBy = paidBy;
        this.splitType = splitType;
        this.splitDetails = splitDetails;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    public User getPaidBy() {
        return paidBy;
    }

    public SplitType getSplitType() {
        return splitType;
    }

    public Map<User, Double> getSplitDetails() {
        return splitDetails;
    }

    /**
     * Builds an EQUAL split map: amount divided equally among participants.
     */
    public static Map<User, Double> buildEqualSplit(double amount, List<User> participants) {
        Map<User, Double> map = new java.util.LinkedHashMap<>();
        double share = Math.round((amount / participants.size()) * 100.0) / 100.0;
        for (User u : participants) {
            map.put(u, share);
        }
        return map;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-15s | Rs.%-8.2f | Paid by: %-10s | Split: %s%n",
                description, amount, paidBy.getName(), splitType));
        for (Map.Entry<User, Double> entry : splitDetails.entrySet()) {
            sb.append(String.format("    -> %s owes Rs.%.2f%n", entry.getKey().getName(), entry.getValue()));
        }
        return sb.toString();
    }
}
