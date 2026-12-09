package com.expensetracker.dsa;

import java.util.*;

public class ExpenseGraph {

    public static class TraversalStep {
        public String currentNode;
        public List<String> visitedNodes;
        public List<String> traversalOrder;
        public List<String> frontier; // Queue for BFS, Stack for DFS
        public String explanation;

        public TraversalStep(String currentNode, List<String> visited, List<String> order, List<String> frontier, String explanation) {
            this.currentNode = currentNode;
            this.visitedNodes = new ArrayList<>(visited);
            this.traversalOrder = new ArrayList<>(order);
            this.frontier = new ArrayList<>(frontier);
            this.explanation = explanation;
        }
    }

    public static class TraversalResult {
        public String algorithm;
        public String startNode;
        public List<String> order;
        public List<TraversalStep> steps;

        public TraversalResult(String algorithm, String startNode, List<String> order, List<TraversalStep> steps) {
            this.algorithm = algorithm;
            this.startNode = startNode;
            this.order = order;
            this.steps = steps;
        }
    }

    // Adjacency List: Node -> List of adjacent nodes
    private Map<String, List<String>> adjList;

    public ExpenseGraph() {
        adjList = new LinkedHashMap<>();
        buildDefaultGraph();
    }

    public final void addEdge(String u, String v) {
        adjList.putIfAbsent(u, new ArrayList<>());
        adjList.putIfAbsent(v, new ArrayList<>());
        if (!adjList.get(u).contains(v)) {
            adjList.get(u).add(v);
        }
    }

    public final void buildDefaultGraph() {
        // Food relationships
        addEdge("Food", "Grocery");
        addEdge("Food", "Restaurant");
        addEdge("Food", "Snacks");

        // Travel relationships
        addEdge("Travel", "Bus");
        addEdge("Travel", "Train");
        addEdge("Travel", "Flight");

        // Bills relationships
        addEdge("Bills", "Electricity");
        addEdge("Bills", "Water");
        addEdge("Bills", "Internet");

        // Cross-category connections (e.g., Grocery can connect to Snacks, Restaurant to Entertainment)
        addEdge("Grocery", "Snacks");
        addEdge("Restaurant", "Entertainment");
        addEdge("Entertainment", "Movies");
        addEdge("Entertainment", "Gaming");
    }

    public Map<String, List<String>> getAdjacencyList() {
        return adjList;
    }

    // Generates Adjacency Matrix
    public Map<String, Object> getAdjacencyMatrix() {
        List<String> nodes = new ArrayList<>(adjList.keySet());
        int n = nodes.size();
        int[][] matrix = new int[n][n];

        for (int i = 0; i < n; i++) {
            String u = nodes.get(i);
            List<String> neighbors = adjList.get(u);
            if (neighbors != null) {
                for (String v : neighbors) {
                    int j = nodes.indexOf(v);
                    if (j != -1) {
                        matrix[i][j] = 1;
                    }
                }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("nodes", nodes);
        result.put("matrix", matrix);
        return result;
    }

    // 1. Breadth-First Search (BFS)
    public TraversalResult bfs(String startNode) {
        List<String> order = new ArrayList<>();
        List<TraversalStep> steps = new ArrayList<>();

        if (!adjList.containsKey(startNode)) {
            return new TraversalResult("BFS", startNode, order, steps);
        }

        Set<String> visited = new LinkedHashSet<>();
        Queue<String> queue = new LinkedList<>();

        visited.add(startNode);
        queue.add(startNode);

        steps.add(new TraversalStep(startNode, new ArrayList<>(visited), order, 
                new ArrayList<>(queue), "Enqueue start node: " + startNode));

        while (!queue.isEmpty()) {
            String curr = queue.poll();
            order.add(curr);

            steps.add(new TraversalStep(curr, new ArrayList<>(visited), new ArrayList<>(order), 
                    new ArrayList<>(queue), "Dequeue and process node: " + curr));

            List<String> neighbors = adjList.getOrDefault(curr, Collections.emptyList());
            for (String neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                    steps.add(new TraversalStep(neighbor, new ArrayList<>(visited), new ArrayList<>(order), 
                            new ArrayList<>(queue), String.format("Discover unvisited neighbor '%s', enqueue.", neighbor)));
                }
            }
        }

        return new TraversalResult("BFS", startNode, order, steps);
    }

    // 2. Depth-First Search (DFS)
    public TraversalResult dfs(String startNode) {
        List<String> order = new ArrayList<>();
        List<TraversalStep> steps = new ArrayList<>();

        if (!adjList.containsKey(startNode)) {
            return new TraversalResult("DFS", startNode, order, steps);
        }

        Set<String> visited = new LinkedHashSet<>();
        dfsRecursive(startNode, visited, order, steps);

        return new TraversalResult("DFS", startNode, order, steps);
    }

    private void dfsRecursive(String curr, Set<String> visited, List<String> order, List<TraversalStep> steps) {
        visited.add(curr);
        order.add(curr);

        steps.add(new TraversalStep(curr, new ArrayList<>(visited), new ArrayList<>(order), 
                new ArrayList<>(visited), "Visit node and push to call stack: " + curr));

        List<String> neighbors = adjList.getOrDefault(curr, Collections.emptyList());
        for (String neighbor : neighbors) {
            if (!visited.contains(neighbor)) {
                steps.add(new TraversalStep(curr, new ArrayList<>(visited), new ArrayList<>(order), 
                        new ArrayList<>(visited), String.format("Traverse deeper into unvisited neighbor '%s'", neighbor)));
                dfsRecursive(neighbor, visited, order, steps);
            }
        }
    }
}
