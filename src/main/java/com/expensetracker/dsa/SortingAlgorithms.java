package com.expensetracker.dsa;

import com.expensetracker.model.Transaction;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Demonstrates Sorting Algorithms on Transaction records:
 * 1. Bubble Sort - O(n^2)
 * 2. Insertion Sort - O(n^2)
 * 3. Quick Sort - Best/Avg O(n log n), Worst O(n^2)
 */
public class SortingAlgorithms {

    public static class SortResult {
        public String algorithm;
        public String sortBy;
        public String sortOrder;
        public List<Transaction> sortedList;
        public int comparisons;
        public int swaps;
        public long executionTimeNanos;
        public String timeComplexity;
        public String spaceComplexity;

        public SortResult(String algorithm, String sortBy, String sortOrder, 
                          List<Transaction> sortedList, int comparisons, int swaps, 
                          long timeNanos, String timeComp, String spaceComp) {
            this.algorithm = algorithm;
            this.sortBy = sortBy;
            this.sortOrder = sortOrder;
            this.sortedList = sortedList;
            this.comparisons = comparisons;
            this.swaps = swaps;
            this.executionTimeNanos = timeNanos;
            this.timeComplexity = timeComp;
            this.spaceComplexity = spaceComp;
        }
    }

    private static Comparator<Transaction> getComparator(String sortBy, boolean ascending) {
        Comparator<Transaction> comp;
        switch (sortBy.toLowerCase()) {
            case "date":
                comp = Comparator.comparing(Transaction::getTransactionDate);
                break;
            case "category":
                comp = Comparator.comparing(Transaction::getCategoryName);
                break;
            case "id":
                comp = Comparator.comparingInt(Transaction::getId);
                break;
            case "amount":
            default:
                comp = Comparator.comparingDouble(Transaction::getAmount);
                break;
        }
        return ascending ? comp : comp.reversed();
    }

    // 1. Bubble Sort
    public static SortResult bubbleSort(List<Transaction> input, String sortBy, boolean ascending) {
        List<Transaction> list = new ArrayList<>(input);
        Comparator<Transaction> comp = getComparator(sortBy, ascending);
        int comparisons = 0;
        int swaps = 0;
        long start = System.nanoTime();

        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                comparisons++;
                if (comp.compare(list.get(j), list.get(j + 1)) > 0) {
                    Transaction temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                    swaps++;
                    swapped = true;
                }
            }
            if (!swapped) break;
        }
        long duration = System.nanoTime() - start;

        return new SortResult("Bubble Sort", sortBy, ascending ? "Ascending" : "Descending",
                list, comparisons, swaps, duration, "O(n²)", "O(1)");
    }

    // 2. Insertion Sort
    public static SortResult insertionSort(List<Transaction> input, String sortBy, boolean ascending) {
        List<Transaction> list = new ArrayList<>(input);
        Comparator<Transaction> comp = getComparator(sortBy, ascending);
        int comparisons = 0;
        int swaps = 0;
        long start = System.nanoTime();

        int n = list.size();
        for (int i = 1; i < n; i++) {
            Transaction key = list.get(i);
            int j = i - 1;

            while (j >= 0) {
                comparisons++;
                if (comp.compare(list.get(j), key) > 0) {
                    list.set(j + 1, list.get(j));
                    swaps++;
                    j--;
                } else {
                    break;
                }
            }
            list.set(j + 1, key);
        }
        long duration = System.nanoTime() - start;

        return new SortResult("Insertion Sort", sortBy, ascending ? "Ascending" : "Descending",
                list, comparisons, swaps, duration, "O(n²)", "O(1)");
    }

    // 3. Quick Sort
    public static SortResult quickSort(List<Transaction> input, String sortBy, boolean ascending) {
        List<Transaction> list = new ArrayList<>(input);
        Comparator<Transaction> comp = getComparator(sortBy, ascending);
        int[] stats = {0, 0}; // [comparisons, swaps]
        long start = System.nanoTime();

        if (!list.isEmpty()) {
            quickSortRec(list, 0, list.size() - 1, comp, stats);
        }
        long duration = System.nanoTime() - start;

        return new SortResult("Quick Sort", sortBy, ascending ? "Ascending" : "Descending",
                list, stats[0], stats[1], duration, "Best/Avg: O(n log n), Worst: O(n²)", "O(log n)");
    }

    private static void quickSortRec(List<Transaction> list, int low, int high, 
                                     Comparator<Transaction> comp, int[] stats) {
        if (low < high) {
            int pi = partition(list, low, high, comp, stats);
            quickSortRec(list, low, pi - 1, comp, stats);
            quickSortRec(list, pi + 1, high, comp, stats);
        }
    }

    private static int partition(List<Transaction> list, int low, int high, 
                                 Comparator<Transaction> comp, int[] stats) {
        Transaction pivot = list.get(high);
        int i = low - 1;

        for (int j = low; j < high; j++) {
            stats[0]++; // comparison
            if (comp.compare(list.get(j), pivot) <= 0) {
                i++;
                Transaction temp = list.get(i);
                list.set(i, list.get(j));
                list.set(j, temp);
                stats[1]++; // swap
            }
        }

        Transaction temp = list.get(i + 1);
        list.set(i + 1, list.get(high));
        list.set(high, temp);
        stats[1]++; // swap

        return i + 1;
    }

    // 4. Merge Sort - O(n log n)
    public static SortResult mergeSort(List<Transaction> input, String sortBy, boolean ascending) {
        List<Transaction> list = new ArrayList<>(input);
        Comparator<Transaction> comp = getComparator(sortBy, ascending);
        int[] stats = {0, 0}; // [comparisons, merges/swaps]
        long start = System.nanoTime();

        if (list.size() > 1) {
            mergeSortRec(list, 0, list.size() - 1, comp, stats);
        }
        long duration = System.nanoTime() - start;

        return new SortResult("Merge Sort", sortBy, ascending ? "Ascending" : "Descending",
                list, stats[0], stats[1], duration, "Best/Avg/Worst: O(n log n)", "O(n)");
    }

    private static void mergeSortRec(List<Transaction> list, int l, int r, 
                                     Comparator<Transaction> comp, int[] stats) {
        if (l < r) {
            int m = l + (r - l) / 2;
            mergeSortRec(list, l, m, comp, stats);
            mergeSortRec(list, m + 1, r, comp, stats);
            merge(list, l, m, r, comp, stats);
        }
    }

    private static void merge(List<Transaction> list, int l, int m, int r, 
                              Comparator<Transaction> comp, int[] stats) {
        int n1 = m - l + 1;
        int n2 = r - m;

        List<Transaction> L = new ArrayList<>(n1);
        List<Transaction> R = new ArrayList<>(n2);

        for (int i = 0; i < n1; ++i) L.add(list.get(l + i));
        for (int j = 0; j < n2; ++j) R.add(list.get(m + 1 + j));

        int i = 0, j = 0;
        int k = l;
        while (i < n1 && j < n2) {
            stats[0]++; // comparison
            if (comp.compare(L.get(i), R.get(j)) <= 0) {
                list.set(k, L.get(i));
                i++;
            } else {
                list.set(k, R.get(j));
                j++;
            }
            stats[1]++; // merge placement
            k++;
        }

        while (i < n1) {
            list.set(k, L.get(i));
            i++;
            k++;
            stats[1]++;
        }

        while (j < n2) {
            list.set(k, R.get(j));
            j++;
            k++;
            stats[1]++;
        }
    }
}
