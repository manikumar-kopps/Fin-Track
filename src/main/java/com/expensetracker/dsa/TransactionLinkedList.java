package com.expensetracker.dsa;

import com.expensetracker.model.Transaction;
import java.util.ArrayList;
import java.util.List;

public class TransactionLinkedList {

    public static class TransactionNode {
        public Transaction data;
        public TransactionNode next;

        public TransactionNode(Transaction data) {
            this.data = data;
            this.next = null;
        }
    }

    private TransactionNode head;
    private int size;

    public TransactionLinkedList() {
        this.head = null;
        this.size = 0;
    }

    public TransactionNode getHead() {
        return head;
    }

    // Insert at tail
    public void insert(Transaction transaction) {
        TransactionNode newNode = new TransactionNode(transaction);
        if (head == null) {
            head = newNode;
        } else {
            TransactionNode curr = head;
            while (curr.next != null) {
                curr = curr.next;
            }
            curr.next = newNode;
        }
        size++;
    }

    // Insert at head (alternative insertion)
    public void insertAtHead(Transaction transaction) {
        TransactionNode newNode = new TransactionNode(transaction);
        newNode.next = head;
        head = newNode;
        size++;
    }

    // Delete by transaction ID
    public Transaction delete(int transactionId) {
        TransactionNode curr = head;
        TransactionNode prev = null;

        while (curr != null) {
            if (curr.data.getId() == transactionId) {
                if (prev == null) {
                    head = curr.next;
                } else {
                    prev.next = curr.next;
                }
                size--;
                return curr.data;
            }
            prev = curr;
            curr = curr.next;
        }
        return null;
    }

    // Search by transaction ID
    public Transaction searchById(int id) {
        TransactionNode curr = head;
        while (curr != null) {
            if (curr.data.getId() == id) {
                return curr.data;
            }
            curr = curr.next;
        }
        return null;
    }

    // Search by description (linear search)
    public List<Transaction> searchByDescription(String query) {
        List<Transaction> results = new ArrayList<>();
        TransactionNode curr = head;
        while (curr != null) {
            if (curr.data.getDescription().toLowerCase().contains(query.toLowerCase())) {
                results.add(curr.data);
            }
            curr = curr.next;
        }
        return results;
    }

    // Traverse and collect all transactions
    public List<Transaction> toList() {
        List<Transaction> list = new ArrayList<>();
        TransactionNode curr = head;
        while (curr != null) {
            list.add(curr.data);
            curr = curr.next;
        }
        return list;
    }

    public int getSize() {
        return size;
    }

    public boolean isEmpty() {
        return head == null;
    }

    // Generates visual text representation of the linked list
    // HEAD -> [₹320 Swiggy] -> [₹18000 Rent] -> NULL
    public List<String> getVisualNodes() {
        return getVisualNodes(1);
    }

    public List<String> getVisualNodes(int userId) {
        List<String> nodes = new ArrayList<>();
        TransactionNode curr = head;
        while (curr != null) {
            if (curr.data.getUserId() == userId) {
                nodes.add(String.format("ID #%d: %s (₹%.2f)",
                        curr.data.getId(), curr.data.getDescription(), curr.data.getAmount()));
            }
            curr = curr.next;
        }
        return nodes;
    }

    public int getSize(int userId) {
        int count = 0;
        TransactionNode curr = head;
        while (curr != null) {
            if (curr.data.getUserId() == userId)
                count++;
            curr = curr.next;
        }
        return count;
    }
}
