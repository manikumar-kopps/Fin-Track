package com.expensetracker.dsa;

import com.expensetracker.model.Transaction;
import java.util.ArrayList;
import java.util.List;

/**
 * Custom Stack data structure implemented using linked list nodes.
 * Used for Undo Operations (LIFO: Last-In-First-Out).
 * Example:
 * TOP -> [Delete Expense: Swiggy ₹320] -> [Add Expense: Uber ₹250] -> BOTTOM
 */
public class ActionStack {

    public static class ActionNode {
        public String actionType; // "ADD", "DELETE", "EDIT"
        public Transaction transaction;
        public Transaction previousState; // for EDIT undo
        public String timestamp;
        public ActionNode next;

        public ActionNode(String actionType, Transaction transaction) {
            this.actionType = actionType;
            this.transaction = transaction;
            this.previousState = null;
            this.timestamp = java.time.LocalTime.now().toString().substring(0, 8);
            this.next = null;
        }

        public ActionNode(String actionType, Transaction transaction, Transaction previousState) {
            this(actionType, transaction);
            this.previousState = previousState;
        }
    }

    private ActionNode top;
    private int size;

    public ActionStack() {
        this.top = null;
        this.size = 0;
    }

    public void push(String actionType, Transaction transaction) {
        ActionNode node = new ActionNode(actionType, transaction);
        node.next = top;
        top = node;
        size++;
    }

    public void pushEdit(Transaction updated, Transaction previous) {
        ActionNode node = new ActionNode("EDIT", updated, previous);
        node.next = top;
        top = node;
        size++;
    }

    public ActionNode pop() {
        if (isEmpty()) return null;
        ActionNode popped = top;
        top = top.next;
        size--;
        return popped;
    }

    public ActionNode peek() {
        return top;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int getSize() {
        return size;
    }

    // Returns a list representing the stack from TOP to BOTTOM for visualizer
    public List<String> getVisualStack() {
        return getVisualStack(1);
    }

    public List<String> getVisualStack(int userId) {
        List<String> list = new ArrayList<>();
        ActionNode curr = top;
        while (curr != null) {
            if (curr.transaction != null && curr.transaction.getUserId() == userId) {
                list.add(String.format("[%s] %s (₹%.2f) @ %s", 
                        curr.actionType, curr.transaction.getDescription(), 
                        curr.transaction.getAmount(), curr.timestamp));
            }
            curr = curr.next;
        }
        return list;
    }

    public int getSize(int userId) {
        int count = 0;
        ActionNode curr = top;
        while (curr != null) {
            if (curr.transaction != null && curr.transaction.getUserId() == userId) count++;
            curr = curr.next;
        }
        return count;
    }
}
