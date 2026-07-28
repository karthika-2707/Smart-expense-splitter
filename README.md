# Smart Expense Splitter (Java Mini Project)

## How to compile & run
1. Open terminal in the `src` folder.
2. Compile:
   ```
   javac *.java
   ```
3. Run:
   ```
   java ExpenseSplitterApp
   ```

## Files
- User.java              -> represents a member and their balance
- Expense.java            -> represents one expense entry + split logic (Equal/Exact/Percentage)
- Group.java              -> manages members + expenses, calculates balances
- SettlementEngine.java   -> CORE DSA PART: greedy debt-simplification algorithm using max-heaps (PriorityQueue) to find the minimum number of transactions to settle all debts
- ExpenseSplitterApp.java -> main menu-driven console app

## Sample flow
1. Enter group name + members (e.g. Karthika, Arjun, Divya)
2. Add an expense: description, amount, who paid, split type, participants
3. View Balances -> see who owes / is owed
4. View Optimal Settlement Plan -> minimum transactions to settle everyone (the "smart" part)
