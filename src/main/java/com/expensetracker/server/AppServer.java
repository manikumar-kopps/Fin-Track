package com.expensetracker.server;

import com.expensetracker.dsa.*;
import com.expensetracker.model.*;
import com.expensetracker.service.ExpenseService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

/**
 * Built-in high-performance REST API Server for Expense Tracker.
 * Serves modern web assets and provides full REST endpoints for transactions,
 * budgets, and all Data Structure visualizations.
 */
public class AppServer {

    private final int port;
    private final ExpenseService service;
    private HttpServer server;

    public AppServer(int port) {
        this.port = port;
        this.service = new ExpenseService();
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);

        // Static files handler
        server.createContext("/", new StaticFileHandler());

        // REST API Handlers
        server.createContext("/api/auth/login", new AuthLoginHandler());
        server.createContext("/api/auth/register", new AuthRegisterHandler());
        server.createContext("/api/summary", new SummaryHandler());
        server.createContext("/api/transactions", new TransactionsHandler());
        server.createContext("/api/undo", new UndoHandler());
        server.createContext("/api/categories", new CategoriesHandler());
        server.createContext("/api/budgets", new BudgetsHandler());
        server.createContext("/api/queue", new QueueHandler());

        // DSA Visualizer APIs
        server.createContext("/api/dsa/expression", new ExpressionHandler());
        server.createContext("/api/dsa/linkedlist", new LinkedListHandler());
        server.createContext("/api/dsa/stack", new StackHandler());
        server.createContext("/api/dsa/categorytree", new CategoryTreeHandler());
        server.createContext("/api/dsa/bst", new BSTHandler());
        server.createContext("/api/dsa/graph", new GraphHandler());
        server.createContext("/api/dsa/search", new SearchHandler());
        server.createContext("/api/dsa/sort", new SortHandler());
        server.createContext("/api/dsa/greedy", new GreedyHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("======================================================================");
        System.out.println("  Expense Tracker – DSA Financial Management System is LIVE!");
        System.out.println("  Open your browser and navigate to: http://localhost:" + port);
        System.out.println("======================================================================");
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    // Helper to send JSON responses
    private static void sendJsonResponse(HttpExchange exchange, int statusCode, Object data) throws IOException {
        String json = JsonUtil.toJson(data);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, X-User-Id");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody();
             Scanner s = new Scanner(is, StandardCharsets.UTF_8.name())) {
            return s.useDelimiter("\\A").hasNext() ? s.next() : "";
        }
    }

    private static Map<String, String> parseQueryParams(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null) return params;
        for (String param : query.split("&")) {
            String[] pair = param.split("=");
            if (pair.length > 1) {
                try {
                    params.put(URLDecoder.decode(pair[0], StandardCharsets.UTF_8.name()),
                               URLDecoder.decode(pair[1], StandardCharsets.UTF_8.name()));
                } catch (Exception ignored) {}
            }
        }
        return params;
    }

    private static int getUserIdFromExchange(HttpExchange exchange) {
        String header = exchange.getRequestHeaders().getFirst("X-User-Id");
        if (header != null && !header.trim().isEmpty()) {
            try { return Integer.parseInt(header.trim()); } catch (Exception ignored) {}
        }
        Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
        if (query.containsKey("userId")) {
            try { return Integer.parseInt(query.get("userId").trim()); } catch (Exception ignored) {}
        }
        return 1;
    }

    // --- Static File Handler ---
    class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if ("/".equals(path) || path.isEmpty()) {
                path = "/index.html";
            }

            File staticDir = new File("src/main/resources/static");
            File file = new File(staticDir, path);

            if (!file.exists() || file.isDirectory()) {
                file = new File(staticDir, "index.html");
            }

            if (!file.exists()) {
                String notFound = "<h1>404 Not Found</h1>";
                exchange.sendResponseHeaders(404, notFound.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(notFound.getBytes());
                }
                return;
            }

            String contentType = "text/plain";
            if (file.getName().endsWith(".html")) contentType = "text/html; charset=UTF-8";
            else if (file.getName().endsWith(".css")) contentType = "text/css; charset=UTF-8";
            else if (file.getName().endsWith(".js")) contentType = "application/javascript; charset=UTF-8";
            else if (file.getName().endsWith(".json")) contentType = "application/json";
            else if (file.getName().endsWith(".svg")) contentType = "image/svg+xml";

            byte[] bytes = Files.readAllBytes(file.toPath());
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    // --- REST Handlers ---

    class SummaryHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            int userId = getUserIdFromExchange(exchange);
            sendJsonResponse(exchange, 200, service.getFinancialSummary(userId));
        }
    }

    class TransactionsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if ("OPTIONS".equalsIgnoreCase(method)) {
                sendJsonResponse(exchange, 204, "");
                return;
            }

            int userId = getUserIdFromExchange(exchange);

            if ("GET".equalsIgnoreCase(method)) {
                sendJsonResponse(exchange, 200, service.getAllTransactions(userId));
            } else if ("POST".equalsIgnoreCase(method)) {
                try {
                    String body = readRequestBody(exchange);
                    Map<String, String> map = JsonUtil.parseJsonMap(body);

                    int reqUserId = userId;
                    if (map.containsKey("userId")) {
                        try { reqUserId = Integer.parseInt(map.get("userId")); } catch (Exception ignored) {}
                    }

                    String desc = map.getOrDefault("description", "").trim();
                    double amount = Double.parseDouble(map.getOrDefault("amount", "0.0"));
                    if (desc.isEmpty() || amount <= 0) {
                        Map<String, Object> err = new HashMap<>();
                        err.put("error", "Description must be non-empty and amount must be positive.");
                        sendJsonResponse(exchange, 400, err);
                        return;
                    }
                    String type = map.getOrDefault("type", "EXPENSE");
                    int categoryId = Integer.parseInt(map.getOrDefault("categoryId", "3"));
                    String payment = map.getOrDefault("paymentMethod", "UPI");
                    String date = map.getOrDefault("transactionDate", java.time.LocalDate.now().toString());

                    Transaction created = service.addTransaction(reqUserId, desc, amount, type, categoryId, payment, date);
                    sendJsonResponse(exchange, 201, created);
                } catch (NumberFormatException e) {
                    Map<String, Object> err = new HashMap<>();
                    err.put("error", "Invalid numeric format in request.");
                    sendJsonResponse(exchange, 400, err);
                }
            } else if ("PUT".equalsIgnoreCase(method)) {
                try {
                    String[] parts = path.split("/");
                    int id = Integer.parseInt(parts[parts.length - 1]);
                    String body = readRequestBody(exchange);
                    Map<String, String> map = JsonUtil.parseJsonMap(body);

                    int reqUserId = userId;
                    if (map.containsKey("userId")) {
                        try { reqUserId = Integer.parseInt(map.get("userId")); } catch (Exception ignored) {}
                    }

                    String desc = map.getOrDefault("description", "Updated Expense").trim();
                    double amount = Double.parseDouble(map.getOrDefault("amount", "0.0"));
                    if (desc.isEmpty() || amount <= 0) {
                        Map<String, Object> err = new HashMap<>();
                        err.put("error", "Description must be non-empty and amount must be positive.");
                        sendJsonResponse(exchange, 400, err);
                        return;
                    }
                    String type = map.getOrDefault("type", "EXPENSE");
                    int categoryId = Integer.parseInt(map.getOrDefault("categoryId", "3"));
                    String payment = map.getOrDefault("paymentMethod", "UPI");
                    String date = map.getOrDefault("transactionDate", java.time.LocalDate.now().toString());

                    Transaction updated = service.updateTransaction(id, reqUserId, desc, amount, type, categoryId, payment, date);
                    sendJsonResponse(exchange, updated != null ? 200 : 404, updated);
                } catch (NumberFormatException e) {
                    Map<String, Object> err = new HashMap<>();
                    err.put("error", "Invalid transaction ID or numeric field.");
                    sendJsonResponse(exchange, 400, err);
                }
            } else if ("DELETE".equalsIgnoreCase(method)) {
                try {
                    String[] parts = path.split("/");
                    int id = Integer.parseInt(parts[parts.length - 1]);
                    boolean deleted = service.deleteTransaction(id, userId);
                    Map<String, Object> resp = new HashMap<>();
                    resp.put("success", deleted);
                    sendJsonResponse(exchange, deleted ? 200 : 404, resp);
                } catch (NumberFormatException e) {
                    Map<String, Object> err = new HashMap<>();
                    err.put("error", "Invalid transaction ID.");
                    sendJsonResponse(exchange, 400, err);
                }
            }
        }
    }

    class UndoHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 204, "");
                return;
            }
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                int userId = getUserIdFromExchange(exchange);
                boolean undone = service.undoLastAction(userId);
                Map<String, Object> resp = new HashMap<>();
                resp.put("success", undone);
                resp.put("message", undone ? "Last action successfully reverted!" : "No actions available to undo.");
                sendJsonResponse(exchange, 200, resp);
            } else {
                sendJsonResponse(exchange, 405, "Method Not Allowed");
            }
        }
    }

    class CategoriesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendJsonResponse(exchange, 200, service.getAllCategories());
        }
    }

    class BudgetsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if ("OPTIONS".equalsIgnoreCase(method)) {
                sendJsonResponse(exchange, 204, "");
                return;
            }
            int userId = getUserIdFromExchange(exchange);
            if ("POST".equalsIgnoreCase(method)) {
                try {
                    String body = readRequestBody(exchange);
                    Map<String, String> map = JsonUtil.parseJsonMap(body);
                    int catId = Integer.parseInt(map.getOrDefault("categoryId", "3"));
                    double amount = Double.parseDouble(map.getOrDefault("amount", "0"));
                    if (amount <= 0) {
                        Map<String, Object> err = new HashMap<>();
                        err.put("error", "Budget amount must be positive.");
                        sendJsonResponse(exchange, 400, err);
                        return;
                    }
                    Budget saved = service.setOrUpdateBudget(userId, catId, amount);
                    sendJsonResponse(exchange, 200, saved);
                } catch (NumberFormatException e) {
                    Map<String, Object> err = new HashMap<>();
                    err.put("error", "Invalid category or budget amount.");
                    sendJsonResponse(exchange, 400, err);
                }
            } else {
                sendJsonResponse(exchange, 200, service.getAllBudgets(userId));
            }
        }
    }

    class QueueHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                Map<String, Object> resp = new HashMap<>();
                resp.put("queue", service.getPendingQueue().toList());
                resp.put("visual", service.getPendingQueue().getVisualQueue());
                sendJsonResponse(exchange, 200, resp);
            } else if ("POST".equalsIgnoreCase(method)) {
                String path = exchange.getRequestURI().getPath();
                if (path.endsWith("/process")) {
                    Transaction processed = service.processNextPendingBill();
                    Map<String, Object> resp = new HashMap<>();
                    resp.put("success", processed != null);
                    resp.put("processed", processed);
                    sendJsonResponse(exchange, 200, resp);
                } else {
                    String body = readRequestBody(exchange);
                    Map<String, String> map = JsonUtil.parseJsonMap(body);
                    String desc = map.getOrDefault("description", "Upcoming Bill");
                    double amount = Double.parseDouble(map.getOrDefault("amount", "500.0"));
                    int catId = Integer.parseInt(map.getOrDefault("categoryId", "7"));
                    String payment = map.getOrDefault("paymentMethod", "UPI");
                    String date = map.getOrDefault("date", java.time.LocalDate.now().plusDays(5).toString());

                    service.enqueueBill(desc, amount, catId, payment, date);
                    Map<String, Object> resp = new HashMap<>();
                    resp.put("success", true);
                    sendJsonResponse(exchange, 201, resp);
                }
            }
        }
    }

    // --- DSA Handlers ---

    class ExpressionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String body = readRequestBody(exchange);
            Map<String, String> map = JsonUtil.parseJsonMap(body);
            String expr = map.getOrDefault("expression", "(500 + 200) * 2");
            try {
                ExpressionStackEvaluator.EvaluationResult res = ExpressionStackEvaluator.evaluateWithTrace(expr);
                sendJsonResponse(exchange, 200, res);
            } catch (Exception e) {
                Map<String, Object> err = new HashMap<>();
                err.put("error", e.getMessage());
                sendJsonResponse(exchange, 400, err);
            }
        }
    }

    class LinkedListHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            int userId = getUserIdFromExchange(exchange);
            Map<String, Object> resp = new HashMap<>();
            resp.put("size", service.getTransactionList().getSize(userId));
            resp.put("nodes", service.getTransactionList().getVisualNodes(userId));
            sendJsonResponse(exchange, 200, resp);
        }
    }

    class StackHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            int userId = getUserIdFromExchange(exchange);
            Map<String, Object> resp = new HashMap<>();
            resp.put("size", service.getUndoStack(userId).getSize(userId));
            resp.put("stack", service.getUndoStack(userId).getVisualStack(userId));
            sendJsonResponse(exchange, 200, resp);
        }
    }

    class CategoryTreeHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String, Object> resp = new HashMap<>();
            resp.put("inorder", service.getCategoryTree().getInorder());
            resp.put("preorder", service.getCategoryTree().getPreorder());
            resp.put("postorder", service.getCategoryTree().getPostorder());
            sendJsonResponse(exchange, 200, resp);
        }
    }

    class BSTHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            int userId = getUserIdFromExchange(exchange);
            Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
            double target = Double.parseDouble(query.getOrDefault("amount", "500"));
            
            TransactionBST bst = new TransactionBST();
            for (Transaction t : service.getAllTransactions(userId)) {
                bst.insert(t);
            }
            TransactionBST.SearchResult result = bst.search(target);
            sendJsonResponse(exchange, 200, result);
        }
    }

    class GraphHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
            String start = query.getOrDefault("start", "Food");
            String algo = query.getOrDefault("algo", "BFS");

            ExpenseGraph.TraversalResult result = "DFS".equalsIgnoreCase(algo) ? 
                    service.getExpenseGraph().dfs(start) : 
                    service.getExpenseGraph().bfs(start);

            Map<String, Object> resp = new HashMap<>();
            resp.put("traversal", result);
            resp.put("adjList", service.getExpenseGraph().getAdjacencyList());
            resp.put("matrix", service.getExpenseGraph().getAdjacencyMatrix());

            sendJsonResponse(exchange, 200, resp);
        }
    }

    class SearchHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            int userId = getUserIdFromExchange(exchange);
            Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
            String type = query.getOrDefault("type", "linear");

            if ("binary".equalsIgnoreCase(type)) {
                double amount = Double.parseDouble(query.getOrDefault("amount", "500"));
                // Sort transactions ascending by amount first
                List<Transaction> userList = service.getAllTransactions(userId);
                List<Transaction> sorted = SortingAlgorithms.quickSort(userList, "amount", true).sortedList;
                SearchAlgorithms.BinarySearchResult res = SearchAlgorithms.binarySearch(sorted, amount);
                sendJsonResponse(exchange, 200, res);
            } else {
                String q = query.getOrDefault("q", "Swiggy");
                SearchAlgorithms.LinearSearchResult res = SearchAlgorithms.linearSearch(service.getAllTransactions(userId), q);
                sendJsonResponse(exchange, 200, res);
            }
        }
    }

    class SortHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            int userId = getUserIdFromExchange(exchange);
            Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
            String algo = query.getOrDefault("algo", "quick");
            String by = query.getOrDefault("by", "amount");
            boolean asc = !"desc".equalsIgnoreCase(query.getOrDefault("order", "asc"));

            List<Transaction> list = service.getAllTransactions(userId);
            SortingAlgorithms.SortResult result;

            if ("bubble".equalsIgnoreCase(algo)) {
                result = SortingAlgorithms.bubbleSort(list, by, asc);
            } else if ("insertion".equalsIgnoreCase(algo)) {
                result = SortingAlgorithms.insertionSort(list, by, asc);
            } else if ("merge".equalsIgnoreCase(algo)) {
                result = SortingAlgorithms.mergeSort(list, by, asc);
            } else {
                result = SortingAlgorithms.quickSort(list, by, asc);
            }

            sendJsonResponse(exchange, 200, result);
        }
    }

    class AuthLoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 204, "");
                return;
            }
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, "Method Not Allowed");
                return;
            }

            String body = readRequestBody(exchange);
            Map<String, String> map = JsonUtil.parseJsonMap(body);
            String email = map.getOrDefault("email", "");
            String password = map.getOrDefault("password", "");

            User user = service.loginUser(email, password);
            Map<String, Object> resp = new HashMap<>();
            if (user != null) {
                resp.put("success", true);
                resp.put("id", user.getId());
                resp.put("name", user.getName());
                resp.put("email", user.getEmail());
                resp.put("message", "Login successful!");
                sendJsonResponse(exchange, 200, resp);
            } else {
                resp.put("success", false);
                resp.put("message", "Invalid email or password.");
                sendJsonResponse(exchange, 401, resp);
            }
        }
    }

    class AuthRegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 204, "");
                return;
            }
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, "Method Not Allowed");
                return;
            }

            String body = readRequestBody(exchange);
            Map<String, String> map = JsonUtil.parseJsonMap(body);
            String name = map.getOrDefault("name", "").trim();
            String email = map.getOrDefault("email", "").trim();
            String password = map.getOrDefault("password", "").trim();

            Map<String, Object> resp = new HashMap<>();
            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                resp.put("success", false);
                resp.put("message", "All fields are required.");
                sendJsonResponse(exchange, 400, resp);
                return;
            }

            User user = service.registerUser(name, email, password);
            if (user != null) {
                resp.put("success", true);
                resp.put("id", user.getId());
                resp.put("name", user.getName());
                resp.put("email", user.getEmail());
                resp.put("message", "Account created successfully!");
                sendJsonResponse(exchange, 201, resp);
            } else {
                resp.put("success", false);
                resp.put("message", "An account with this email already exists.");
                sendJsonResponse(exchange, 409, resp);
            }
        }
    }

    class GreedyHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 204, "");
                return;
            }

            int userId = getUserIdFromExchange(exchange);
            Map<String, String> params = parseQueryParams(exchange.getRequestURI().getQuery());
            String action = params.getOrDefault("action", "optimize");

            if ("notes".equalsIgnoreCase(action)) {
                double amount = 0.0;
                try {
                    amount = Double.parseDouble(params.getOrDefault("amount", "1850"));
                } catch (Exception ignored) {}
                sendJsonResponse(exchange, 200, service.calculateGreedyNotes(amount));
            } else {
                double budget = 0.0;
                try {
                    budget = Double.parseDouble(params.getOrDefault("budget", "0"));
                } catch (Exception ignored) {}
                sendJsonResponse(exchange, 200, service.runGreedyBudgetOptimization(userId, budget));
            }
        }
    }
}
