package com.expensetracker.dsa;

import java.util.ArrayList;
import java.util.List;

public class CategoryBinaryTree {

    public static class TreeNode {
        public String name;
        public double budget;
        public TreeNode left;
        public TreeNode right;

        public TreeNode(String name, double budget) {
            this.name = name;
            this.budget = budget;
            this.left = null;
            this.right = null;
        }
    }

    private TreeNode root;

    public CategoryBinaryTree() {
        buildDefaultTree();
    }

    public TreeNode getRoot() {
        return root;
    }

    public final void buildDefaultTree() {
        // Root: Expenses
        root = new TreeNode("Expenses", 45000.0);

        // Level 1
        root.left = new TreeNode("Needs", 26000.0);
        root.right = new TreeNode("Wants", 19000.0);

        // Level 2 (Needs)
        root.left.left = new TreeNode("Food", 8000.0);
        root.left.right = new TreeNode("Rent", 18000.0);

        // Level 2 (Wants)
        root.right.left = new TreeNode("Shopping", 9000.0);
        root.right.right = new TreeNode("Travel", 10000.0);
    }

    // Inorder: Left -> Root -> Right
    public List<String> getInorder() {
        List<String> result = new ArrayList<>();
        inorderHelper(root, result);
        return result;
    }

    private void inorderHelper(TreeNode node, List<String> result) {
        if (node == null)
            return;
        inorderHelper(node.left, result);
        result.add(String.format("%s (₹%.0f)", node.name, node.budget));
        inorderHelper(node.right, result);
    }

    // Preorder: Root -> Left -> Right
    public List<String> getPreorder() {
        List<String> result = new ArrayList<>();
        preorderHelper(root, result);
        return result;
    }

    private void preorderHelper(TreeNode node, List<String> result) {
        if (node == null)
            return;
        result.add(String.format("%s (₹%.0f)", node.name, node.budget));
        preorderHelper(node.left, result);
        preorderHelper(node.right, result);
    }

    // Postorder: Left -> Right -> Root
    public List<String> getPostorder() {
        List<String> result = new ArrayList<>();
        postorderHelper(root, result);
        return result;
    }

    private void postorderHelper(TreeNode node, List<String> result) {
        if (node == null)
            return;
        postorderHelper(node.left, result);
        postorderHelper(node.right, result);
        result.add(String.format("%s (₹%.0f)", node.name, node.budget));
    }
}
