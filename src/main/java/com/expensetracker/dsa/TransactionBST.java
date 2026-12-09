package com.expensetracker.dsa;

import com.expensetracker.model.Transaction;
import java.util.ArrayList;
import java.util.List;

public class TransactionBST {

    public static class BSTNode {
        public Transaction transaction;
        public double key; // indexed by amount
        public BSTNode left;
        public BSTNode right;

        public BSTNode(Transaction transaction) {
            this.transaction = transaction;
            this.key = transaction.getAmount();
            this.left = null;
            this.right = null;
        }
    }

    public static class SearchResult {
        public boolean found;
        public Transaction transaction;
        public List<String> searchPath;
        public int comparisons;

        public SearchResult(boolean found, Transaction transaction, List<String> searchPath, int comparisons) {
            this.found = found;
            this.transaction = transaction;
            this.searchPath = searchPath;
            this.comparisons = comparisons;
        }
    }

    private BSTNode root;

    public TransactionBST() {
        this.root = null;
    }

    public BSTNode getRoot() {
        return root;
    }

    // Insert transaction
    public void insert(Transaction transaction) {
        root = insertRec(root, transaction);
    }

    private BSTNode insertRec(BSTNode node, Transaction transaction) {
        if (node == null) {
            return new BSTNode(transaction);
        }
        if (transaction.getAmount() < node.key) {
            node.left = insertRec(node.left, transaction);
        } else {
            node.right = insertRec(node.right, transaction);
        }
        return node;
    }

    // Search by amount recording search path
    public SearchResult search(double targetAmount) {
        List<String> path = new ArrayList<>();
        int[] comparisons = {0};
        Transaction found = searchRec(root, targetAmount, path, comparisons);
        return new SearchResult(found != null, found, path, comparisons[0]);
    }

    private Transaction searchRec(BSTNode node, double target, List<String> path, int[] comparisons) {
        if (node == null) {
            path.add("Reached NULL → Value not found");
            return null;
        }

        comparisons[0]++;
        if (Math.abs(node.key - target) < 1e-4) {
            path.add(String.format("Node ₹%.2f (%s) == Target ₹%.2f ✓ [MATCH FOUND]", 
                    node.key, node.transaction.getDescription(), target));
            return node.transaction;
        }

        if (target < node.key) {
            path.add(String.format("Target ₹%.2f < Current ₹%.2f → Go LEFT to left subtree", target, node.key));
            return searchRec(node.left, target, path, comparisons);
        } else {
            path.add(String.format("Target ₹%.2f > Current ₹%.2f → Go RIGHT to right subtree", target, node.key));
            return searchRec(node.right, target, path, comparisons);
        }
    }

    // Inorder traversal returns transactions naturally sorted ascending
    public List<Transaction> inorder() {
        List<Transaction> list = new ArrayList<>();
        inorderRec(root, list);
        return list;
    }

    private void inorderRec(BSTNode node, List<Transaction> list) {
        if (node == null) return;
        inorderRec(node.left, list);
        list.add(node.transaction);
        inorderRec(node.right, list);
    }

    // Range Query
    public List<Transaction> rangeQuery(double minAmount, double maxAmount) {
        List<Transaction> result = new ArrayList<>();
        rangeRec(root, minAmount, maxAmount, result);
        return result;
    }

    private void rangeRec(BSTNode node, double minAmt, double maxAmt, List<Transaction> result) {
        if (node == null) return;
        if (node.key > minAmt) rangeRec(node.left, minAmt, maxAmt, result);
        if (node.key >= minAmt && node.key <= maxAmt) result.add(node.transaction);
        if (node.key < maxAmt) rangeRec(node.right, minAmt, maxAmt, result);
    }

    public void clear() {
        root = null;
    }
}
