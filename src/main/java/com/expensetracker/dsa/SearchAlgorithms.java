package com.expensetracker.dsa;

import com.expensetracker.model.Transaction;
import java.util.ArrayList;
import java.util.List;

/**
 * Demonstrates Searching Algorithms:
 * 1. Linear Search - O(n)
 * 2. Binary Search - O(log n)
 */
public class SearchAlgorithms {

    public static class LinearSearchResult {
        public boolean found;
        public Transaction item;
        public int comparisons;
        public List<String> steps;
        public String complexity = "O(n)";

        public LinearSearchResult(boolean found, Transaction item, int comparisons, List<String> steps) {
            this.found = found;
            this.item = item;
            this.comparisons = comparisons;
            this.steps = steps;
        }
    }

    public static class BinarySearchResult {
        public boolean found;
        public Transaction item;
        public int comparisons;
        public List<String> steps;
        public String complexity = "O(log n)";

        public BinarySearchResult(boolean found, Transaction item, int comparisons, List<String> steps) {
            this.found = found;
            this.item = item;
            this.comparisons = comparisons;
            this.steps = steps;
        }
    }

    // 1. Linear Search on Transaction list by description
    public static LinearSearchResult linearSearch(List<Transaction> list, String query) {
        List<String> steps = new ArrayList<>();
        int comparisons = 0;
        String q = query.toLowerCase().trim();

        for (int i = 0; i < list.size(); i++) {
            comparisons++;
            Transaction t = list.get(i);
            boolean match = t.getDescription().toLowerCase().contains(q) || 
                            t.getCategoryName().toLowerCase().contains(q);

            if (match) {
                steps.add(String.format("Step %d: Checked '%s' (₹%.2f) → MATCH FOUND ✓", 
                        comparisons, t.getDescription(), t.getAmount()));
                return new LinearSearchResult(true, t, comparisons, steps);
            } else {
                steps.add(String.format("Step %d: Checked '%s' (₹%.2f) → No Match ✗", 
                        comparisons, t.getDescription(), t.getAmount()));
            }
        }

        steps.add("Search concluded: Element not found.");
        return new LinearSearchResult(false, null, comparisons, steps);
    }

    // 2. Binary Search on Sorted Transactions by Amount
    public static BinarySearchResult binarySearch(List<Transaction> sortedList, double targetAmount) {
        List<String> steps = new ArrayList<>();
        int comparisons = 0;

        int low = 0;
        int high = sortedList.size() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            Transaction midTrans = sortedList.get(mid);
            double midAmount = midTrans.getAmount();
            comparisons++;

            if (Math.abs(midAmount - targetAmount) < 1e-4) {
                steps.add(String.format("Step %d: [Low=%d, High=%d] Mid=%d ('%s', ₹%.2f) == Target ₹%.2f → MATCH FOUND ✓", 
                        comparisons, low, high, mid, midTrans.getDescription(), midAmount, targetAmount));
                return new BinarySearchResult(true, midTrans, comparisons, steps);
            }

            if (midAmount < targetAmount) {
                steps.add(String.format("Step %d: [Low=%d, High=%d] Mid=%d ('%s', ₹%.2f) < Target ₹%.2f → Move RIGHT (New Low=%d)", 
                        comparisons, low, high, mid, midTrans.getDescription(), midAmount, targetAmount, mid + 1));
                low = mid + 1;
            } else {
                steps.add(String.format("Step %d: [Low=%d, High=%d] Mid=%d ('%s', ₹%.2f) > Target ₹%.2f → Move LEFT (New High=%d)", 
                        comparisons, low, high, mid, midTrans.getDescription(), midAmount, targetAmount, mid - 1));
                high = mid - 1;
            }
        }

        steps.add("Search concluded: Value not present in list.");
        return new BinarySearchResult(false, null, comparisons, steps);
    }
}
