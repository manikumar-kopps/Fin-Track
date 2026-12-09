# Expense Tracker – Data Structures & Algorithms Based Financial Management System

A modern, responsive, full-stack financial web application engineered with deeply integrated Data Structures and Algorithms (DSA). Designed to look and feel like a modern commercial fintech SaaS dashboard while simultaneously functioning as a comprehensive academic DSA project.

---

## 🌟 Key Application Features

- **Financial Dashboard:** Real-time KPI stat cards for Total Balance, Income, Expenses, Monthly Budget, and Savings Rate in Indian Rupees (`₹`).
- **Interactive Analytics:** HTML5 Canvas visual charts including:
  - Expenses by Category (Doughnut Chart)
  - Monthly Income vs. Expenses (Bar Chart)
  - 7-Day Spending Trend (Line Chart)
  - Category Budget Utilization Progress Bars
- **Full CRUD Transactions:** Add, edit, delete, and view transactions with multi-criteria search, category filters, type toggles, and sorting.
- **Dedicated "DSA Visualizer" Dashboard:** Interactive, step-by-step visualizations for **all 11 Data Structures & Algorithms**.
- **Dark / Light Theme:** Seamless toggle with local storage persistence.
- **Mobile Responsive:** Collapsible sidebar, responsive cards, and clean typography.

---

## 🚀 How to Run the Application

### Option 1: Using the provided `run.sh` script (Easiest)

```bash
chmod +x run.sh
./run.sh
```

### Option 2: Using standard `javac` and `java`

```bash
mkdir -p bin
javac -d bin $(find src/main/java -name "*.java")
java -cp bin com.expensetracker.Main 8080
```

Once started, open your browser and navigate to:
👉 **`http://localhost:8080`**

---

## Project work done

01

Linear Data Structures Implementation
Matching class names found

- TransactionLinkedList — stores connected transaction records.
- TransactionQueue — processes transactions in FIFO order.
- ActionStack — maintains a stack of actions.
- ExpressionStackEvaluator — evaluates expressions using a stack.
  Example: Store expenses, process pending transactions, or maintain an action history.

02

Hierarchical and Graph Structures
Matching class names found

- CategoryBinaryTree — binary tree for category organization.
- TransactionBST — binary search tree for transaction lookup.
- ExpenseGraph — graph representation and traversal.
  Example: Organize expense categories, search transactions in a tree, and traverse relationships between categories or transactions.

03

Searching and Sorting Operations
Matching class names found

- SearchAlgorithms — linear search and binary search.
- SortingAlgorithms — sorting transaction records.
  Example: Find a transaction by its ID or amount and sort expenses from highest to lowest
