package com.expensetracker.service;

import com.expensetracker.dsa.*;
import com.expensetracker.model.*;
import java.util.*;

/**
 * Service orchestrating financial business logic and directly synchronizing
 * with Data Structures (Linked List, Stack, Queue, BST, Category Tree, Graph).
 */
public class ExpenseService {

    private final Map<Integer, Category> categories = new LinkedHashMap<>();
    private final Map<Integer, Budget> budgets = new LinkedHashMap<>();
    private final Map<String, User> usersByEmail = new LinkedHashMap<>();
    private int nextUserId = 2;
    private int nextTransactionId = 13;
    private int nextBudgetId = 7;

    // --- Core DSA Storage Instances ---
    private final TransactionLinkedList transactionList = new TransactionLinkedList();
    private final Map<Integer, ActionStack> userUndoStacks = new HashMap<>();
    private final TransactionQueue pendingQueue = new TransactionQueue();
    private final TransactionBST amountBST = new TransactionBST();
    private final CategoryBinaryTree categoryTree = new CategoryBinaryTree();
    private final ExpenseGraph expenseGraph = new ExpenseGraph();

    private ActionStack getOrCreateUndoStack(int userId) {
        return userUndoStacks.computeIfAbsent(userId, k -> new ActionStack());
    }

    public ExpenseService() {
        initUsers();
        initCategories();
        initSampleData();
        initBudgets();
    }

    private void initUsers() {
        User defaultUser = new User(1, "Mani Kumar", "mani@example.com", "password123");
        User demoUser = new User(2, "Demo Student", "demo@example.com", "demo123");
        usersByEmail.put(defaultUser.getEmail().toLowerCase(), defaultUser);
        usersByEmail.put(demoUser.getEmail().toLowerCase(), demoUser);
        nextUserId = 3;
    }

    public synchronized User registerUser(String name, String email, String password) {
        String key = email.trim().toLowerCase();
        if (usersByEmail.containsKey(key)) {
            return null; // Already exists
        }
        User newUser = new User(nextUserId++, name.trim(), key, password);
        usersByEmail.put(key, newUser);
        return newUser;
    }

    public synchronized User loginUser(String email, String password) {
        String key = email.trim().toLowerCase();
        User u = usersByEmail.get(key);
        if (u != null && u.getPassword().equals(password)) {
            return u;
        }
        return null;
    }

    public User getUserByEmail(String email) {
        return usersByEmail.get(email.trim().toLowerCase());
    }

    private void initCategories() {
        categories.put(1, new Category(1, "Salary", "INCOME", "#10B981", "briefcase"));
        categories.put(2, new Category(2, "Freelance", "INCOME", "#059669", "laptop"));
        categories.put(3, new Category(3, "Food & Dining", "EXPENSE", "#EF4444", "utensils"));
        categories.put(4, new Category(4, "Rent & Housing", "EXPENSE", "#F59E0B", "home"));
        categories.put(5, new Category(5, "Travel & Transport", "EXPENSE", "#3B82F6", "car"));
        categories.put(6, new Category(6, "Education & Books", "EXPENSE", "#8B5CF6", "book"));
        categories.put(7, new Category(7, "Bills & Utilities", "EXPENSE", "#EC4899", "zap"));
        categories.put(8, new Category(8, "Entertainment", "EXPENSE", "#6366F1", "film"));
        categories.put(9, new Category(9, "Shopping", "EXPENSE", "#14B8A6", "shopping-bag"));
        categories.put(10, new Category(10, "Healthcare", "EXPENSE", "#F97316", "heart-pulse"));
    }

    private void initSampleData() {
        List<Transaction> samples = Arrays.asList(
            new Transaction(1,  1, "Monthly Salary Credit", 65000.00, "INCOME",  1, "Salary", "Bank Transfer", "2026-10-01"),
            new Transaction(2,  1, "Apartment Monthly Rent", 18000.00, "EXPENSE", 4, "Rent & Housing", "Bank Transfer", "2026-10-02"),
            new Transaction(3,  1, "Grocery Restock at D-Mart", 4250.00, "EXPENSE", 3, "Food & Dining", "UPI", "2026-10-03"),
            new Transaction(4,  1, "Electricity & Water Bill", 2150.00, "EXPENSE", 7, "Bills & Utilities", "UPI", "2026-10-04"),
            new Transaction(5,  1, "Swiggy Dinner Order", 320.00, "EXPENSE", 3, "Food & Dining", "UPI", "2026-10-04"),
            new Transaction(6,  1, "Freelance UI Project", 12000.00, "INCOME",  2, "Freelance", "Bank Transfer", "2026-10-05"),
            new Transaction(7,  1, "Uber Commute to Office", 250.00, "EXPENSE", 5, "Travel & Transport", "UPI", "2026-10-05"),
            new Transaction(8,  1, "Algorithm & DSA Books", 800.00, "EXPENSE", 6, "Education & Books", "Debit Card", "2026-10-06"),
            new Transaction(9,  1, "Weekend Movie & Popcorn", 450.00, "EXPENSE", 8, "Entertainment", "Credit Card", "2026-10-06"),
            new Transaction(10, 1, "Local Metro Pass", 50.00, "EXPENSE", 5, "Travel & Transport", "Cash", "2026-10-07"),
            new Transaction(11, 1, "Pharmacy & Vitamins", 620.00, "EXPENSE", 10, "Healthcare", "UPI", "2026-10-07"),
            new Transaction(12, 1, "Zomato Team Lunch", 480.00, "EXPENSE", 3, "Food & Dining", "UPI", "2026-10-07")
        );

        for (Transaction t : samples) {
            transactionList.insert(t);
            amountBST.insert(t);
        }

        // Initialize pending queue with realistic upcoming bills
        pendingQueue.enqueue(new Transaction(101, 1, "Fiber Internet Bill", 999.00, "EXPENSE", 7, "Bills & Utilities", "UPI", "2026-10-12"), "SCHEDULED");
        pendingQueue.enqueue(new Transaction(102, 1, "Car Insurance Premium", 2400.00, "EXPENSE", 5, "Travel & Transport", "Bank Transfer", "2026-10-15"), "SCHEDULED");
        pendingQueue.enqueue(new Transaction(103, 1, "Netflix & Spotify Subscription", 649.00, "EXPENSE", 8, "Entertainment", "Credit Card", "2026-10-18"), "PENDING");
    }

    private void initBudgets() {
        budgets.put(1, new Budget(1, 1, 3, "Food & Dining", 8000.00, 10, 2026));
        budgets.put(2, new Budget(2, 1, 4, "Rent & Housing", 18000.00, 10, 2026));
        budgets.put(3, new Budget(3, 1, 5, "Travel & Transport", 4000.00, 10, 2026));
        budgets.put(4, new Budget(4, 1, 7, "Bills & Utilities", 3000.00, 10, 2026));
        budgets.put(5, new Budget(5, 1, 8, "Entertainment", 2500.00, 10, 2026));
        budgets.put(6, new Budget(6, 1, 9, "Shopping", 5000.00, 10, 2026));
        recalculateBudgetSpending();
    }

    private void recalculateBudgetSpending() {
        for (Budget b : budgets.values()) {
            b.setSpent(0.0);
        }
        for (Transaction t : transactionList.toList()) {
            if ("EXPENSE".equalsIgnoreCase(t.getType())) {
                for (Budget b : budgets.values()) {
                    if (b.getUserId() == t.getUserId() && b.getCategoryId() == t.getCategoryId()) {
                        b.setSpent(b.getSpent() + t.getAmount());
                    }
                }
            }
        }
    }

    // --- CRUD Operations connected with Data Structures ---

    public synchronized Transaction addTransaction(int userId, String desc, double amount, String type, 
                                                   int categoryId, String paymentMethod, String date) {
        Category cat = categories.get(categoryId);
        String catName = cat != null ? cat.getName() : "General";

        Transaction t = new Transaction(nextTransactionId++, userId, desc, amount, type, categoryId, catName, paymentMethod, date);

        // 1. Insert into Linked List
        transactionList.insert(t);

        // 2. Insert into BST
        amountBST.insert(t);

        // 3. Push to User Undo Stack
        getOrCreateUndoStack(userId).push("ADD", t);

        // 4. Update budgets
        recalculateBudgetSpending();

        return t;
    }

    public synchronized boolean deleteTransaction(int id, int userId) {
        Transaction existing = transactionList.searchById(id);
        if (existing == null || existing.getUserId() != userId) {
            return false;
        }

        // 1. Delete from Linked List
        Transaction deleted = transactionList.delete(id);
        if (deleted != null) {
            // 2. Push to User Undo Stack
            getOrCreateUndoStack(userId).push("DELETE", deleted);

            // 3. Rebuild BST
            rebuildBST();

            // 4. Update budgets
            recalculateBudgetSpending();
            return true;
        }
        return false;
    }

    public synchronized Transaction updateTransaction(int id, int userId, String desc, double amount, String type, 
                                                      int categoryId, String paymentMethod, String date) {
        Transaction existing = transactionList.searchById(id);
        if (existing == null || existing.getUserId() != userId) return null;

        // Clone previous state for undo
        Transaction prev = new Transaction(existing.getId(), existing.getUserId(), existing.getDescription(), 
                existing.getAmount(), existing.getType(), existing.getCategoryId(), existing.getCategoryName(), 
                existing.getPaymentMethod(), existing.getTransactionDate());

        Category cat = categories.get(categoryId);
        String catName = cat != null ? cat.getName() : "General";

        existing.setDescription(desc);
        existing.setAmount(amount);
        existing.setType(type);
        existing.setCategoryId(categoryId);
        existing.setCategoryName(catName);
        existing.setPaymentMethod(paymentMethod);
        existing.setTransactionDate(date);

        // Record edit on User Undo Stack
        getOrCreateUndoStack(userId).pushEdit(existing, prev);

        rebuildBST();
        recalculateBudgetSpending();
        return existing;
    }

    public synchronized boolean undoLastAction(int userId) {
        ActionStack stack = getOrCreateUndoStack(userId);
        ActionStack.ActionNode node = stack.pop();
        if (node == null || node.transaction == null) {
            return false;
        }

        if ("ADD".equals(node.actionType)) {
            // Revert addition -> delete transaction
            transactionList.delete(node.transaction.getId());
            rebuildBST();
            recalculateBudgetSpending();
            return true;
        } else if ("DELETE".equals(node.actionType)) {
            // Revert deletion -> re-insert transaction
            transactionList.insert(node.transaction);
            rebuildBST();
            recalculateBudgetSpending();
            return true;
        } else if ("EDIT".equals(node.actionType) && node.previousState != null) {
            // Revert edit -> restore previous values
            Transaction curr = transactionList.searchById(node.transaction.getId());
            if (curr != null) {
                curr.setDescription(node.previousState.getDescription());
                curr.setAmount(node.previousState.getAmount());
                curr.setType(node.previousState.getType());
                curr.setCategoryId(node.previousState.getCategoryId());
                curr.setCategoryName(node.previousState.getCategoryName());
                curr.setPaymentMethod(node.previousState.getPaymentMethod());
                curr.setTransactionDate(node.previousState.getTransactionDate());
                rebuildBST();
                recalculateBudgetSpending();
                return true;
            }
        }
        return false;
    }

    private void rebuildBST() {
        amountBST.clear();
        for (Transaction t : transactionList.toList()) {
            amountBST.insert(t);
        }
    }

    // --- Queue Operations for Scheduled Bills ---
    public synchronized Transaction processNextPendingBill() {
        Transaction bill = pendingQueue.dequeue();
        if (bill != null) {
            // Convert pending bill to active recorded transaction
            Transaction recorded = new Transaction(nextTransactionId++, 1, bill.getDescription(), 
                    bill.getAmount(), bill.getType(), bill.getCategoryId(), bill.getCategoryName(), 
                    bill.getPaymentMethod(), bill.getTransactionDate());
            transactionList.insert(recorded);
            amountBST.insert(recorded);
            getOrCreateUndoStack(1).push("ADD", recorded);
            recalculateBudgetSpending();
            return recorded;
        }
        return null;
    }

    public synchronized void enqueueBill(String desc, double amount, int categoryId, String paymentMethod, String dueDate) {
        Category cat = categories.get(categoryId);
        String catName = cat != null ? cat.getName() : "Bills";
        Transaction t = new Transaction(nextTransactionId++, 1, desc, amount, "EXPENSE", categoryId, catName, paymentMethod, dueDate);
        pendingQueue.enqueue(t, "SCHEDULED");
    }

    // --- Analytical Calculations (Problem Solving Algorithms) ---
    public Map<String, Object> getFinancialSummary(int userId) {
        double totalIncome = 0.0;
        double totalExpenses = 0.0;
        double highestExpense = 0.0;
        double lowestExpense = Double.MAX_VALUE;
        int expenseCount = 0;
        Map<String, Double> categoryTotals = new LinkedHashMap<>();

        for (Transaction t : transactionList.toList()) {
            if (t.getUserId() != userId) continue;

            if ("INCOME".equalsIgnoreCase(t.getType())) {
                totalIncome += t.getAmount();
            } else {
                totalExpenses += t.getAmount();
                expenseCount++;
                if (t.getAmount() > highestExpense) highestExpense = t.getAmount();
                if (t.getAmount() < lowestExpense) lowestExpense = t.getAmount();

                categoryTotals.put(t.getCategoryName(), 
                        categoryTotals.getOrDefault(t.getCategoryName(), 0.0) + t.getAmount());
            }
        }

        if (lowestExpense == Double.MAX_VALUE) lowestExpense = 0.0;
        double balance = totalIncome - totalExpenses;
        double avgExpense = expenseCount > 0 ? (totalExpenses / expenseCount) : 0.0;

        // Find max spending category
        String maxCategory = "None";
        double maxCatAmount = 0.0;
        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            if (entry.getValue() > maxCatAmount) {
                maxCatAmount = entry.getValue();
                maxCategory = entry.getKey();
            }
        }

        // Budget summary
        double totalBudget = 0.0;
        double totalBudgetSpent = 0.0;
        for (Budget b : getAllBudgets(userId)) {
            totalBudget += b.getAmount();
            totalBudgetSpent += b.getSpent();
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalIncome", totalIncome);
        summary.put("totalExpenses", totalExpenses);
        summary.put("balance", balance);
        summary.put("savingsRate", totalIncome > 0 ? Math.max(0, (balance / totalIncome) * 100.0) : 0.0);
        summary.put("highestExpense", highestExpense);
        summary.put("lowestExpense", lowestExpense);
        summary.put("averageExpense", avgExpense);
        summary.put("maxSpendingCategory", maxCategory);
        summary.put("maxCategoryAmount", maxCatAmount);
        summary.put("totalBudget", totalBudget);
        summary.put("totalBudgetSpent", totalBudgetSpent);
        summary.put("remainingBudget", Math.max(0.0, totalBudget - totalBudgetSpent));
        summary.put("budgetUtilization", totalBudget > 0 ? (totalBudgetSpent / totalBudget) * 100.0 : 0.0);

        return summary;
    }

    public Map<String, Object> getFinancialSummary() {
        return getFinancialSummary(1);
    }

    // Getters for Controllers / Handlers
    public List<Transaction> getAllTransactions(int userId) {
        List<Transaction> userList = new ArrayList<>();
        for (Transaction t : transactionList.toList()) {
            if (t.getUserId() == userId) {
                userList.add(t);
            }
        }
        return userList;
    }

    public List<Transaction> getAllTransactions() {
        return getAllTransactions(1);
    }

    public Collection<Category> getAllCategories() { return categories.values(); }

    public List<Budget> getAllBudgets(int userId) {
        List<Budget> userBudgets = new ArrayList<>();
        for (Budget b : budgets.values()) {
            if (b.getUserId() == userId) {
                userBudgets.add(b);
            }
        }
        return userBudgets;
    }

    public Collection<Budget> getAllBudgets() { return getAllBudgets(1); }

    public synchronized Budget setOrUpdateBudget(int userId, int categoryId, double amount) {
        Category cat = categories.get(categoryId);
        String catName = cat != null ? cat.getName() : "General";
        for (Budget b : budgets.values()) {
            if (b.getUserId() == userId && b.getCategoryId() == categoryId) {
                b.setAmount(amount);
                recalculateBudgetSpending();
                return b;
            }
        }
        java.time.LocalDate now = java.time.LocalDate.now();
        Budget created = new Budget(nextBudgetId++, userId, categoryId, catName, amount, now.getMonthValue(), now.getYear());
        budgets.put(created.getId(), created);
        recalculateBudgetSpending();
        return created;
    }

    public TransactionLinkedList getTransactionList() { return transactionList; }
    public ActionStack getUndoStack() { return getOrCreateUndoStack(1); }
    public ActionStack getUndoStack(int userId) { return getOrCreateUndoStack(userId); }
    public TransactionQueue getPendingQueue() { return pendingQueue; }
    public TransactionBST getAmountBST() { return amountBST; }
    public CategoryBinaryTree getCategoryTree() { return categoryTree; }
    public ExpenseGraph getExpenseGraph() { return expenseGraph; }

    /**
     * Greedy optimization calculation for user's budget and transactions
     */
    public Map<String, Object> runGreedyBudgetOptimization(int userId, double targetBudget) {
        List<Transaction> userExpenses = new ArrayList<>();
        for (Transaction t : getAllTransactions(userId)) {
            if ("EXPENSE".equalsIgnoreCase(t.getType())) {
                userExpenses.add(t);
            }
        }

        if (userExpenses.isEmpty()) {
            return GreedyExpenseOptimizer.optimizeBudgetPlan(Math.max(0, targetBudget), Collections.emptyList());
        }

        // Map categories to priority scores
        Map<String, Double> priorityMap = new HashMap<>();
        priorityMap.put("Rent & Housing", 10.0);
        priorityMap.put("Bills & Utilities", 9.5);
        priorityMap.put("Healthcare", 9.0);
        priorityMap.put("Education & Books", 8.5);
        priorityMap.put("Food & Dining", 7.5);
        priorityMap.put("Travel & Transport", 5.0);
        priorityMap.put("Shopping", 3.0);
        priorityMap.put("Entertainment", 2.0);

        List<GreedyExpenseOptimizer.ExpenseItem> items = new ArrayList<>();
        for (Transaction t : userExpenses) {
            double prio = priorityMap.getOrDefault(t.getCategoryName(), 4.0);
            items.add(new GreedyExpenseOptimizer.ExpenseItem(t.getDescription(), t.getCategoryName(), t.getAmount(), prio));
        }

        if (targetBudget <= 0) {
            double totalItemsCost = items.stream().mapToDouble(GreedyExpenseOptimizer.ExpenseItem::getCost).sum();
            targetBudget = Math.round(totalItemsCost * 0.75); // Optimize for 75% budget by default
        }

        return GreedyExpenseOptimizer.optimizeBudgetPlan(targetBudget, items);
    }

    public Map<String, Object> calculateGreedyNotes(double amount) {
        return GreedyExpenseOptimizer.calculateMinNotes(amount);
    }
}
