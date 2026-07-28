import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Core algorithmic piece of the project.
 *
 * Instead of settling every individual expense one by one, this engine
 * computes the MINIMUM number of transactions needed to settle every
 * balance in the group, using a greedy approach:
 *
 *   1. Put all creditors (balance > 0) in a max-heap ordered by amount owed to them.
 *   2. Put all debtors (balance < 0) in a max-heap ordered by amount they owe.
 *   3. Repeatedly match the biggest creditor with the biggest debtor:
 *        settle = min(creditor's due, debtor's due)
 *        record transaction: debtor -> creditor : settle
 *        reduce both balances by settle; push back into heap if non-zero.
 *
 * This greedy strategy is a well-known technique for the
 * "minimum cash flow" problem and produces a small number of transactions
 * (not always mathematically the absolute minimum in every edge case,
 * but very close, and simple enough for a mini-project to explain in a viva).
 */
public class SettlementEngine {

    public static class Transaction {
        public final String from;
        public final String to;
        public final double amount;

        public Transaction(String from, String to, double amount) {
            this.from = from;
            this.to = to;
            this.amount = amount;
        }

        @Override
        public String toString() {
            return String.format("%s pays %s -> Rs.%.2f", from, to, amount);
        }
    }

    private static class Balance {
        String name;
        double amount; // always stored positive; sign tracked by which heap it's in

        Balance(String name, double amount) {
            this.name = name;
            this.amount = amount;
        }
    }

    public static List<Transaction> simplifyDebts(Group group) {
        PriorityQueue<Balance> creditors = new PriorityQueue<>(
                Comparator.comparingDouble((Balance b) -> b.amount).reversed());
        PriorityQueue<Balance> debtors = new PriorityQueue<>(
                Comparator.comparingDouble((Balance b) -> b.amount).reversed());

        for (User u : group.getMembers()) {
            double bal = u.getBalance();
            if (bal > 0.01) {
                creditors.add(new Balance(u.getName(), bal));
            } else if (bal < -0.01) {
                debtors.add(new Balance(u.getName(), -bal));
            }
        }

        List<Transaction> transactions = new ArrayList<>();

        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            Balance topCreditor = creditors.poll();
            Balance topDebtor = debtors.poll();

            double settledAmount = Math.min(topCreditor.amount, topDebtor.amount);
            settledAmount = Math.round(settledAmount * 100.0) / 100.0;

            transactions.add(new Transaction(topDebtor.name, topCreditor.name, settledAmount));

            double remainingCredit = Math.round((topCreditor.amount - settledAmount) * 100.0) / 100.0;
            double remainingDebt = Math.round((topDebtor.amount - settledAmount) * 100.0) / 100.0;

            if (remainingCredit > 0.01) {
                creditors.add(new Balance(topCreditor.name, remainingCredit));
            }
            if (remainingDebt > 0.01) {
                debtors.add(new Balance(topDebtor.name, remainingDebt));
            }
        }

        return transactions;
    }

    public static void printSettlementPlan(Group group) {
        List<Transaction> plan = simplifyDebts(group);
        System.out.println("\n----- Optimal Settlement Plan (" + group.getGroupName() + ") -----");
        if (plan.isEmpty()) {
            System.out.println("Everyone is already settled up. Nothing to pay!");
            return;
        }
        for (Transaction t : plan) {
            System.out.println(t);
        }
        System.out.println("Total transactions needed: " + plan.size());
    }
}
