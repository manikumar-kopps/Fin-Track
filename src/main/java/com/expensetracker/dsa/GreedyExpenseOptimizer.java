package com.expensetracker.dsa;

import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;
import java.util.*;

public class GreedyExpenseOptimizer {

    // Standard Indian currency denominations
    private static final int[] DENOMINATIONS = {2000, 500, 200, 100, 50, 20, 10, 5, 2, 1};

    /**
     * Item representing an expense candidate for budget optimization.
     */
    public static class ExpenseItem {
        private final String name;
        private final String category;
        private final double cost;
        private final double priorityWeight; // Priority/utility score (e.g., 10 for essentials, 2 for luxury)
        private final double ratio; // priorityWeight / cost

        public ExpenseItem(String name, String category, double cost, double priorityWeight) {
            this.name = name;
            this.category = category;
            this.cost = cost;
            this.priorityWeight = priorityWeight;
            this.ratio = cost > 0 ? (priorityWeight / cost) : 0;
        }

        public String getName() { return name; }
        public String getCategory() { return category; }
        public double getCost() { return cost; }
        public double getPriorityWeight() { return priorityWeight; }
        public double getRatio() { return ratio; }
    }

    /**
     * 1. Greedy Budget Allocation (Knapsack-style):
     * Given a target budget limit and a list of planned expense items with utility ratings,
     * greedily selects items with the highest priority-to-cost ratio until the budget is exhausted.
     * 
     * Time Complexity: O(n log n) due to sorting by greedy ratio.
     * Space Complexity: O(n).
     */
    public static Map<String, Object> optimizeBudgetPlan(double budgetLimit, List<ExpenseItem> items) {
        List<ExpenseItem> sorted = new ArrayList<>(items);
        // Sort descending by ratio (utility per rupee spent)
        sorted.sort((a, b) -> Double.compare(b.getRatio(), a.getRatio()));

        double totalSpent = 0.0;
        double totalValueScore = 0.0;
        List<Map<String, Object>> accepted = new ArrayList<>();
        List<Map<String, Object>> deferred = new ArrayList<>();

        for (ExpenseItem item : sorted) {
            if (totalSpent + item.getCost() <= budgetLimit) {
                totalSpent += item.getCost();
                totalValueScore += item.getPriorityWeight();

                Map<String, Object> acc = new LinkedHashMap<>();
                acc.put("name", item.getName());
                acc.put("category", item.getCategory());
                acc.put("cost", item.getCost());
                acc.put("priority", item.getPriorityWeight());
                acc.put("ratio", Math.round(item.getRatio() * 1000.0) / 1000.0);
                acc.put("allocated", item.getCost());
                acc.put("status", "Fully Funded");
                accepted.add(acc);
            } else {
                double remaining = budgetLimit - totalSpent;
                Map<String, Object> def = new LinkedHashMap<>();
                def.put("name", item.getName());
                def.put("category", item.getCategory());
                def.put("cost", item.getCost());
                def.put("priority", item.getPriorityWeight());
                def.put("ratio", Math.round(item.getRatio() * 1000.0) / 1000.0);

                if (remaining > 0 && item.getCost() > 0) {
                    // Fractional funding possible
                    double fraction = remaining / item.getCost();
                    def.put("allocated", remaining);
                    def.put("fraction", Math.round(fraction * 100.0));
                    def.put("status", "Partially Funded (" + Math.round(fraction * 100.0) + "%)");
                    totalSpent += remaining;
                    totalValueScore += item.getPriorityWeight() * fraction;
                    accepted.add(def);
                } else {
                    def.put("allocated", 0.0);
                    def.put("status", "Postponed");
                    deferred.add(def);
                }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("algorithm", "Greedy Ratio Selection (Fractional Knapsack Strategy)");
        result.put("timeComplexity", "O(n log n)");
        result.put("spaceComplexity", "O(n)");
        result.put("budgetLimit", budgetLimit);
        result.put("totalAllocated", totalSpent);
        result.put("unallocatedBudget", Math.max(0, budgetLimit - totalSpent));
        result.put("totalUtilityScore", Math.round(totalValueScore * 10.0) / 10.0);
        result.put("fundedCount", accepted.size());
        result.put("deferredCount", deferred.size());
        result.put("fundedItems", accepted);
        result.put("deferredItems", deferred);
        return result;
    }

    /**
     * 2. Greedy Cash Denomination Calculator:
     * Minimum number of currency notes required to dispense/pay a given amount.
     * 
     * Time Complexity: O(k) where k is the number of denominations.
     * Space Complexity: O(k).
     */
    public static Map<String, Object> calculateMinNotes(double amount) {
        int amt = (int) Math.round(amount);
        int remaining = amt;
        int totalNotes = 0;
        List<Map<String, Object>> breakdown = new ArrayList<>();

        for (int note : DENOMINATIONS) {
            if (remaining >= note) {
                int count = remaining / note;
                remaining = remaining % note;
                totalNotes += count;

                Map<String, Object> entry = new LinkedHashMap<>();
                entry.put("denomination", note);
                entry.put("count", count);
                entry.put("subtotal", note * count);
                breakdown.add(entry);
            }
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("algorithm", "Greedy Coin/Note Change Optimization");
        res.put("originalAmount", amt);
        res.put("totalNotes", totalNotes);
        res.put("breakdown", breakdown);
        return res;
    }

    /**
     * 3. Greedy Cutback Strategy:
     * When current spending exceeds budget or user desires a target saving amount,
     * greedily select and trim from the lowest necessity / highest spending categories first.
     */
    public static Map<String, Object> suggestGreedyCutbacks(double targetSavings, Map<String, Double> categorySpending) {
        // Needs vs Wants weighting
        Map<String, Integer> categoryPriority = new HashMap<>();
        categoryPriority.put("Rent & Housing", 10);
        categoryPriority.put("Bills & Utilities", 9);
        categoryPriority.put("Healthcare", 9);
        categoryPriority.put("Education & Books", 8);
        categoryPriority.put("Food & Dining", 7);
        categoryPriority.put("Travel & Transport", 5);
        categoryPriority.put("Shopping", 2);
        categoryPriority.put("Entertainment", 1);

        // Build list to sort greedily: lowest priority first, highest spend first
        class CatCandidate {
            String name;
            double spend;
            int priority;
            CatCandidate(String n, double s, int p) {
                this.name = n;
                this.spend = s;
                this.priority = p;
            }
        }

        List<CatCandidate> candidates = new ArrayList<>();
        for (Map.Entry<String, Double> entry : categorySpending.entrySet()) {
            if (entry.getValue() > 0) {
                int prio = categoryPriority.getOrDefault(entry.getKey(), 4);
                candidates.add(new CatCandidate(entry.getKey(), entry.getValue(), prio));
            }
        }

        // Greedy choice: lower priority first, then larger spend first
        candidates.sort((a, b) -> {
            if (a.priority != b.priority) {
                return Integer.compare(a.priority, b.priority);
            }
            return Double.compare(b.spend, a.spend);
        });

        double accumulatedSavings = 0.0;
        List<Map<String, Object>> suggestions = new ArrayList<>();

        for (CatCandidate c : candidates) {
            if (accumulatedSavings >= targetSavings) break;

            double maxCut = c.spend * 0.5; // Recommend at most 50% cut per category
            double needed = targetSavings - accumulatedSavings;
            double cut = Math.min(maxCut, needed);

            accumulatedSavings += cut;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("category", c.name);
            item.put("currentSpend", c.spend);
            item.put("recommendedReduction", Math.round(cut));
            item.put("newTargetSpend", Math.round(c.spend - cut));
            item.put("priorityScore", c.priority);
            item.put("rationale", c.priority <= 3 ? "Discretionary spending: high savings potential" : "Moderate trim recommended");
            suggestions.add(item);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("algorithm", "Greedy Discretionary Expense Reduction");
        out.put("targetSavings", targetSavings);
        out.put("achievedSavings", Math.round(accumulatedSavings));
        out.put("suggestions", suggestions);
        return out;
    }
}
