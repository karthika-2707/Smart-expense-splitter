import java.util.Objects;

/**
 * Represents a single user/member in an expense group.
 * balance > 0  -> this user is owed money (creditor)
 * balance < 0  -> this user owes money (debtor)
 * balance == 0 -> settled up
 */
public class User {
    private String name;
    private double balance;

    public User(String name) {
        this.name = name;
        this.balance = 0.0;
    }

    public String getName() {
        return name;
    }

    public double getBalance() {
        return balance;
    }

    public void addToBalance(double amount) {
        this.balance += amount;
        // Round to 2 decimals to avoid floating point drift
        this.balance = Math.round(this.balance * 100.0) / 100.0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return name.equalsIgnoreCase(user.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase());
    }

    @Override
    public String toString() {
        return name;
    }
}
