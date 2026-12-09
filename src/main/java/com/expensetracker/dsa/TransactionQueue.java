package com.expensetracker.dsa;

import com.expensetracker.model.Transaction;
import java.util.ArrayList;
import java.util.List;

/**
 * Custom Queue data structure implemented using linked list nodes.
 * Used for Pending Transactions & Scheduled Bill Processing (FIFO: First-In-First-Out).
 * Example:
 * FRONT -> [Pending: Electricity Bill ₹2150] -> [Pending: Netflix ₹649] <- REAR
 */
public class TransactionQueue {

    public static class QueueNode {
        public Transaction transaction;
        public String status; // "PENDING", "SCHEDULED"
        public QueueNode next;

        public QueueNode(Transaction transaction, String status) {
            this.transaction = transaction;
            this.status = status;
            this.next = null;
        }
    }

    private QueueNode front;
    private QueueNode rear;
    private int size;

    public TransactionQueue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    public void enqueue(Transaction transaction, String status) {
        QueueNode node = new QueueNode(transaction, status);
        if (rear == null) {
            front = rear = node;
        } else {
            rear.next = node;
            rear = node;
        }
        size++;
    }

    public Transaction dequeue() {
        if (isEmpty()) return null;
        QueueNode removed = front;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return removed.transaction;
    }

    public Transaction peek() {
        return front == null ? null : front.transaction;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int getSize() {
        return size;
    }

    // Returns a list from FRONT to REAR for visualizer
    public List<String> getVisualQueue() {
        List<String> list = new ArrayList<>();
        QueueNode curr = front;
        while (curr != null) {
            list.add(String.format("[%s] %s (₹%.2f) Due: %s", 
                    curr.status, curr.transaction.getDescription(), 
                    curr.transaction.getAmount(), curr.transaction.getTransactionDate()));
            curr = curr.next;
        }
        return list;
    }

    public List<Transaction> toList() {
        List<Transaction> list = new ArrayList<>();
        QueueNode curr = front;
        while (curr != null) {
            list.add(curr.transaction);
            curr = curr.next;
        }
        return list;
    }
}
