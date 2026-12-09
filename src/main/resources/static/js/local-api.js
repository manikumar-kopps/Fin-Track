/**
 * Static / GitHub Pages Local API Engine
 * Automatically activates when running on static hosting (e.g., *.github.io or file://)
 * where the Java HTTP backend is unavailable, providing persistent localStorage storage
 * and full JavaScript implementations of the DSA & Greedy algorithms.
 */
(function () {
  const host = window.location.hostname || '';
  const isStaticHost = host.endsWith('github.io') || window.location.protocol === 'file:';

  if (!isStaticHost) {
    // Running against the local Java AppServer; leave fetch untouched.
    return;
  }

  const STORAGE_KEY = 'fintrack_static_db_v1';

  const DEFAULT_CATEGORIES = [
    { id: 1, name: 'Salary', type: 'INCOME', color: '#10B981', icon: 'briefcase' },
    { id: 2, name: 'Freelance', type: 'INCOME', color: '#059669', icon: 'laptop' },
    { id: 3, name: 'Food & Dining', type: 'EXPENSE', color: '#EF4444', icon: 'utensils' },
    { id: 4, name: 'Rent & Housing', type: 'EXPENSE', color: '#F59E0B', icon: 'home' },
    { id: 5, name: 'Travel & Transport', type: 'EXPENSE', color: '#3B82F6', icon: 'car' },
    { id: 6, name: 'Education & Books', type: 'EXPENSE', color: '#8B5CF6', icon: 'book' },
    { id: 7, name: 'Bills & Utilities', type: 'EXPENSE', color: '#EC4899', icon: 'zap' },
    { id: 8, name: 'Entertainment', type: 'EXPENSE', color: '#6366F1', icon: 'film' },
    { id: 9, name: 'Shopping', type: 'EXPENSE', color: '#14B8A6', icon: 'shopping-bag' },
    { id: 10, name: 'Healthcare', type: 'EXPENSE', color: '#F97316', icon: 'heart-pulse' }
  ];

  function createSeedState() {
    return {
      nextUserId: 3,
      nextTransactionId: 13,
      nextBudgetId: 7,
      users: [
        { id: 1, name: 'Mani Kumar', email: 'mani@example.com', password: 'password123' },
        { id: 2, name: 'Demo Student', email: 'demo@example.com', password: 'demo123' }
      ],
      transactions: [
        { id: 1, userId: 1, description: 'Monthly Salary Credit', amount: 65000, type: 'INCOME', categoryId: 1, categoryName: 'Salary', paymentMethod: 'Bank Transfer', transactionDate: '2026-10-01' },
        { id: 2, userId: 1, description: 'Apartment Monthly Rent', amount: 18000, type: 'EXPENSE', categoryId: 4, categoryName: 'Rent & Housing', paymentMethod: 'Bank Transfer', transactionDate: '2026-10-02' },
        { id: 3, userId: 1, description: 'Grocery Restock at D-Mart', amount: 4250, type: 'EXPENSE', categoryId: 3, categoryName: 'Food & Dining', paymentMethod: 'UPI', transactionDate: '2026-10-03' },
        { id: 4, userId: 1, description: 'Electricity & Water Bill', amount: 2150, type: 'EXPENSE', categoryId: 7, categoryName: 'Bills & Utilities', paymentMethod: 'UPI', transactionDate: '2026-10-04' },
        { id: 5, userId: 1, description: 'Swiggy Dinner Order', amount: 320, type: 'EXPENSE', categoryId: 3, categoryName: 'Food & Dining', paymentMethod: 'UPI', transactionDate: '2026-10-04' },
        { id: 6, userId: 1, description: 'Freelance UI Project', amount: 12000, type: 'INCOME', categoryId: 2, categoryName: 'Freelance', paymentMethod: 'Bank Transfer', transactionDate: '2026-10-05' },
        { id: 7, userId: 1, description: 'Uber Commute to Office', amount: 250, type: 'EXPENSE', categoryId: 5, categoryName: 'Travel & Transport', paymentMethod: 'UPI', transactionDate: '2026-10-05' },
        { id: 8, userId: 1, description: 'Algorithm & DSA Books', amount: 800, type: 'EXPENSE', categoryId: 6, categoryName: 'Education & Books', paymentMethod: 'Debit Card', transactionDate: '2026-10-06' },
        { id: 9, userId: 1, description: 'Weekend Movie & Popcorn', amount: 450, type: 'EXPENSE', categoryId: 8, categoryName: 'Entertainment', paymentMethod: 'Credit Card', transactionDate: '2026-10-06' },
        { id: 10, userId: 1, description: 'Local Metro Pass', amount: 50, type: 'EXPENSE', categoryId: 5, categoryName: 'Travel & Transport', paymentMethod: 'Cash', transactionDate: '2026-10-07' },
        { id: 11, userId: 1, description: 'Pharmacy & Vitamins', amount: 620, type: 'EXPENSE', categoryId: 10, categoryName: 'Healthcare', paymentMethod: 'UPI', transactionDate: '2026-10-07' },
        { id: 12, userId: 1, description: 'Zomato Team Lunch', amount: 480, type: 'EXPENSE', categoryId: 3, categoryName: 'Food & Dining', paymentMethod: 'UPI', transactionDate: '2026-10-07' }
      ],
      budgets: [
        { id: 1, userId: 1, categoryId: 3, categoryName: 'Food & Dining', amount: 8000, spent: 0, month: 10, year: 2026 },
        { id: 2, userId: 1, categoryId: 4, categoryName: 'Rent & Housing', amount: 18000, spent: 0, month: 10, year: 2026 },
        { id: 3, userId: 1, categoryId: 5, categoryName: 'Travel & Transport', amount: 4000, spent: 0, month: 10, year: 2026 },
        { id: 4, userId: 1, categoryId: 7, categoryName: 'Bills & Utilities', amount: 3000, spent: 0, month: 10, year: 2026 },
        { id: 5, userId: 1, categoryId: 8, categoryName: 'Entertainment', amount: 2500, spent: 0, month: 10, year: 2026 },
        { id: 6, userId: 1, categoryId: 9, categoryName: 'Shopping', amount: 5000, spent: 0, month: 10, year: 2026 }
      ],
      undoStacks: {}
    };
  }

  function loadDB() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        if (parsed && Array.isArray(parsed.users) && Array.isArray(parsed.transactions)) {
          return parsed;
        }
      }
    } catch (_) {}
    const seed = createSeedState();
    saveDB(seed);
    return seed;
  }

  function saveDB(db) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(db));
  }

  function recalcBudgets(db) {
    db.budgets.forEach(b => { b.spent = 0; });
    db.transactions.forEach(t => {
      if (t.type === 'EXPENSE') {
        db.budgets.forEach(b => {
          if (b.userId === t.userId && b.categoryId === t.categoryId) {
            b.spent += Number(t.amount) || 0;
          }
        });
      }
    });
  }

  function getUserId(urlObj, init) {
    const hdrs = (init && init.headers) || {};
    const hVal = hdrs['X-User-Id'] || hdrs['x-user-id'];
    if (hVal) return parseInt(hVal, 10) || 1;
    const qVal = urlObj.searchParams.get('userId');
    if (qVal) return parseInt(qVal, 10) || 1;
    return 1;
  }

  function jsonResp(status, data) {
    return new Response(JSON.stringify(data), {
      status,
      headers: { 'Content-Type': 'application/json' }
    });
  }

  function evaluateExpression(expr) {
    const values = [];
    const ops = [];
    const prec = op => (op === '+' || op === '-' ? 1 : (op === '*' || op === '/' ? 2 : 0));
    const apply = (op, b, a) => {
      if (op === '+') return a + b;
      if (op === '-') return a - b;
      if (op === '*') return a * b;
      if (op === '/') {
        if (b === 0) throw new Error('Division by zero in expression.');
        return a / b;
      }
      return 0;
    };

    let i = 0;
    while (i < expr.length) {
      const ch = expr[i];
      if (/\s/.test(ch)) { i++; continue; }
      if (/[0-9.]/.test(ch)) {
        let numStr = '';
        while (i < expr.length && /[0-9.]/.test(expr[i])) numStr += expr[i++];
        const val = parseFloat(numStr);
        if (isNaN(val)) throw new Error('Invalid number');
        values.push(val);
        continue;
      }
      if (ch === '(') {
        ops.push(ch);
      } else if (ch === ')') {
        while (ops.length && ops[ops.length - 1] !== '(') {
          if (values.length < 2) throw new Error('Invalid expression syntax');
          const b = values.pop(), a = values.pop();
          values.push(apply(ops.pop(), b, a));
        }
        if (ops.length) ops.pop();
      } else if ('+-*/'.includes(ch)) {
        while (ops.length && ops[ops.length - 1] !== '(' && prec(ops[ops.length - 1]) >= prec(ch)) {
          if (values.length < 2) throw new Error('Invalid expression syntax');
          const b = values.pop(), a = values.pop();
          values.push(apply(ops.pop(), b, a));
        }
        ops.push(ch);
      } else {
        throw new Error('Unsupported character in expression');
      }
      i++;
    }
    while (ops.length) {
      const op = ops.pop();
      if (op === '(' || values.length < 2) throw new Error('Invalid or unbalanced expression');
      const b = values.pop(), a = values.pop();
      values.push(apply(op, b, a));
    }
    return values.length ? values[0] : 0;
  }

  function sortTransactions(list, algo, by, asc) {
    const arr = list.slice();
    const cmp = (a, b) => {
      let d = 0;
      if (by === 'date') d = String(a.transactionDate).localeCompare(String(b.transactionDate));
      else if (by === 'category') d = String(a.categoryName).localeCompare(String(b.categoryName));
      else if (by === 'id') d = a.id - b.id;
      else d = a.amount - b.amount;
      return asc ? d : -d;
    };

    let comparisons = 0;
    let swaps = 0;
    const t0 = performance.now();

    if (algo === 'bubble') {
      for (let i = 0; i < arr.length - 1; i++) {
        let swapped = false;
        for (let j = 0; j < arr.length - i - 1; j++) {
          comparisons++;
          if (cmp(arr[j], arr[j + 1]) > 0) {
            [arr[j], arr[j + 1]] = [arr[j + 1], arr[j]];
            swaps++;
            swapped = true;
          }
        }
        if (!swapped) break;
      }
      return { algorithm: 'Bubble Sort', timeComplexity: 'O(n²)', comparisons, swaps, sortedList: arr, executionTimeNanos: Math.round((performance.now() - t0) * 1e6) };
    }

    if (algo === 'insertion') {
      for (let i = 1; i < arr.length; i++) {
        const key = arr[i];
        let j = i - 1;
        while (j >= 0) {
          comparisons++;
          if (cmp(arr[j], key) > 0) {
            arr[j + 1] = arr[j];
            swaps++;
            j--;
          } else break;
        }
        arr[j + 1] = key;
      }
      return { algorithm: 'Insertion Sort', timeComplexity: 'O(n²)', comparisons, swaps, sortedList: arr, executionTimeNanos: Math.round((performance.now() - t0) * 1e6) };
    }

    if (algo === 'merge') {
      function mergeSort(l, r) {
        if (l >= r) return;
        const m = Math.floor((l + r) / 2);
        mergeSort(l, m);
        mergeSort(m + 1, r);
        const L = arr.slice(l, m + 1);
        const R = arr.slice(m + 1, r + 1);
        let i = 0, j = 0, k = l;
        while (i < L.length && j < R.length) {
          comparisons++;
          arr[k++] = cmp(L[i], R[j]) <= 0 ? L[i++] : R[j++];
          swaps++;
        }
        while (i < L.length) { arr[k++] = L[i++]; swaps++; }
        while (j < R.length) { arr[k++] = R[j++]; swaps++; }
      }
      if (arr.length > 1) mergeSort(0, arr.length - 1);
      return { algorithm: 'Merge Sort', timeComplexity: 'Best/Avg/Worst: O(n log n)', comparisons, swaps, sortedList: arr, executionTimeNanos: Math.round((performance.now() - t0) * 1e6) };
    }

    // Quick Sort
    function quickSort(low, high) {
      if (low < high) {
        const pivot = arr[high];
        let i = low - 1;
        for (let j = low; j < high; j++) {
          comparisons++;
          if (cmp(arr[j], pivot) <= 0) {
            i++;
            [arr[i], arr[j]] = [arr[j], arr[i]];
            swaps++;
          }
        }
        [arr[i + 1], arr[high]] = [arr[high], arr[i + 1]];
        swaps++;
        const pi = i + 1;
        quickSort(low, pi - 1);
        quickSort(pi + 1, high);
      }
    }
    if (arr.length > 1) quickSort(0, arr.length - 1);
    return { algorithm: 'Quick Sort', timeComplexity: 'Best/Avg: O(n log n), Worst: O(n²)', comparisons, swaps, sortedList: arr, executionTimeNanos: Math.round((performance.now() - t0) * 1e6) };
  }

  function runGreedyOptimize(db, userId, targetBudget) {
    const priorityMap = {
      'Rent & Housing': 10.0,
      'Bills & Utilities': 9.5,
      'Healthcare': 9.0,
      'Education & Books': 8.5,
      'Food & Dining': 7.5,
      'Travel & Transport': 5.0,
      'Shopping': 3.0,
      'Entertainment': 2.0
    };
    const expenses = db.transactions.filter(t => t.userId === userId && t.type === 'EXPENSE');
    if (expenses.length === 0) {
      return {
        algorithm: 'Greedy Ratio Selection (Fractional Knapsack Strategy)',
        timeComplexity: 'O(n log n)',
        spaceComplexity: 'O(n)',
        budgetLimit: Math.max(0, targetBudget),
        totalAllocated: 0,
        unallocatedBudget: Math.max(0, targetBudget),
        totalUtilityScore: 0,
        fundedCount: 0,
        deferredCount: 0,
        fundedItems: [],
        deferredItems: []
      };
    }

    const items = expenses.map(t => {
      const prio = priorityMap[t.categoryName] || 4.0;
      const ratio = t.amount > 0 ? prio / t.amount : 0;
      return { name: t.description, category: t.categoryName, cost: t.amount, priority: prio, ratio };
    });

    if (targetBudget <= 0) {
      const totalCost = items.reduce((s, it) => s + it.cost, 0);
      targetBudget = Math.round(totalCost * 0.75);
    }

    items.sort((a, b) => b.ratio - a.ratio);

    let totalSpent = 0;
    let totalScore = 0;
    const fundedItems = [];
    const deferredItems = [];

    items.forEach(item => {
      const roundedRatio = Math.round(item.ratio * 1000) / 1000;
      if (totalSpent + item.cost <= targetBudget) {
        totalSpent += item.cost;
        totalScore += item.priority;
        fundedItems.push({ ...item, ratio: roundedRatio, allocated: item.cost, status: 'Fully Funded' });
      } else {
        const remaining = targetBudget - totalSpent;
        if (remaining > 0 && item.cost > 0) {
          const frac = remaining / item.cost;
          totalSpent += remaining;
          totalScore += item.priority * frac;
          fundedItems.push({
            ...item,
            ratio: roundedRatio,
            allocated: remaining,
            fraction: Math.round(frac * 100),
            status: `Partially Funded (${Math.round(frac * 100)}%)`
          });
        } else {
          deferredItems.push({ ...item, ratio: roundedRatio, allocated: 0, status: 'Postponed' });
        }
      }
    });

    return {
      algorithm: 'Greedy Ratio Selection (Fractional Knapsack Strategy)',
      timeComplexity: 'O(n log n)',
      spaceComplexity: 'O(n)',
      budgetLimit: targetBudget,
      totalAllocated: totalSpent,
      unallocatedBudget: Math.max(0, targetBudget - totalSpent),
      totalUtilityScore: Math.round(totalScore * 10) / 10,
      fundedCount: fundedItems.length,
      deferredCount: deferredItems.length,
      fundedItems,
      deferredItems
    };
  }

  function runGreedyNotes(amount) {
    const denoms = [2000, 500, 200, 100, 50, 20, 10, 5, 2, 1];
    let remaining = Math.round(amount);
    let totalNotes = 0;
    const breakdown = [];
    denoms.forEach(note => {
      if (remaining >= note) {
        const count = Math.floor(remaining / note);
        remaining %= note;
        totalNotes += count;
        breakdown.push({ denomination: note, count, subtotal: note * count });
      }
    });
    return { algorithm: 'Greedy Coin/Note Change Optimization', originalAmount: Math.round(amount), totalNotes, breakdown };
  }

  const nativeFetch = window.fetch.bind(window);

  window.fetch = async function (input, init = {}) {
    const urlStr = typeof input === 'string' ? input : input.url;
    if (!urlStr || (!urlStr.startsWith('/api/') && !urlStr.includes('/api/'))) {
      return nativeFetch(input, init);
    }

    const urlObj = new URL(urlStr, window.location.origin);
    const path = urlObj.pathname.replace(/^\/Fin-Track/, '');
    const method = (init.method || 'GET').toUpperCase();
    const body = init.body ? JSON.parse(init.body) : {};
    const db = loadDB();
    recalcBudgets(db);
    const userId = getUserId(urlObj, init);

    if (path === '/api/auth/login' && method === 'POST') {
      const email = (body.email || '').trim().toLowerCase();
      const user = db.users.find(u => u.email.toLowerCase() === email && u.password === body.password);
      if (user) return jsonResp(200, { success: true, id: user.id, name: user.name, email: user.email, message: 'Login successful!' });
      return jsonResp(401, { success: false, message: 'Invalid email or password.' });
    }

    if (path === '/api/auth/register' && method === 'POST') {
      const name = (body.name || '').trim();
      const email = (body.email || '').trim().toLowerCase();
      const password = (body.password || '').trim();
      if (!name || !email || !password) return jsonResp(400, { success: false, message: 'All fields are required.' });
      if (db.users.some(u => u.email.toLowerCase() === email)) {
        return jsonResp(409, { success: false, message: 'An account with this email already exists.' });
      }
      const user = { id: db.nextUserId++, name, email, password };
      db.users.push(user);
      saveDB(db);
      return jsonResp(201, { success: true, id: user.id, name: user.name, email: user.email, message: 'Account created successfully!' });
    }

    if (path === '/api/categories') {
      return jsonResp(200, DEFAULT_CATEGORIES);
    }

    if (path === '/api/summary') {
      const txs = db.transactions.filter(t => t.userId === userId);
      let totalIncome = 0, totalExpenses = 0, highestExpense = 0, lowestExpense = Number.MAX_VALUE, expCount = 0;
      const catTotals = {};
      txs.forEach(t => {
        if (t.type === 'INCOME') totalIncome += t.amount;
        else {
          totalExpenses += t.amount;
          expCount++;
          if (t.amount > highestExpense) highestExpense = t.amount;
          if (t.amount < lowestExpense) lowestExpense = t.amount;
          catTotals[t.categoryName] = (catTotals[t.categoryName] || 0) + t.amount;
        }
      });
      if (lowestExpense === Number.MAX_VALUE) lowestExpense = 0;
      const balance = totalIncome - totalExpenses;
      let maxCategory = 'None', maxCatAmount = 0;
      Object.entries(catTotals).forEach(([k, v]) => {
        if (v > maxCatAmount) { maxCatAmount = v; maxCategory = k; }
      });
      const userBudgets = db.budgets.filter(b => b.userId === userId);
      const totalBudget = userBudgets.reduce((s, b) => s + b.amount, 0);
      const totalBudgetSpent = userBudgets.reduce((s, b) => s + b.spent, 0);
      return jsonResp(200, {
        totalIncome,
        totalExpenses,
        balance,
        savingsRate: totalIncome > 0 ? Math.max(0, (balance / totalIncome) * 100) : 0,
        highestExpense,
        lowestExpense,
        averageExpense: expCount > 0 ? totalExpenses / expCount : 0,
        maxSpendingCategory: maxCategory,
        maxCategoryAmount: maxCatAmount,
        totalBudget,
        totalBudgetSpent,
        remainingBudget: Math.max(0, totalBudget - totalBudgetSpent),
        budgetUtilization: totalBudget > 0 ? (totalBudgetSpent / totalBudget) * 100 : 0
      });
    }

    if (path === '/api/transactions' && method === 'GET') {
      return jsonResp(200, db.transactions.filter(t => t.userId === userId));
    }

    if (path === '/api/transactions' && method === 'POST') {
      const reqUid = body.userId ? parseInt(body.userId, 10) : userId;
      const desc = (body.description || '').trim();
      const amount = parseFloat(body.amount);
      if (!desc || isNaN(amount) || amount <= 0) {
        return jsonResp(400, { error: 'Description must be non-empty and amount must be positive.' });
      }
      const catId = parseInt(body.categoryId || 3, 10);
      const cat = DEFAULT_CATEGORIES.find(c => c.id === catId);
      const created = {
        id: db.nextTransactionId++,
        userId: reqUid,
        description: desc,
        amount,
        type: body.type || 'EXPENSE',
        categoryId: catId,
        categoryName: cat ? cat.name : 'General',
        paymentMethod: body.paymentMethod || 'UPI',
        transactionDate: body.transactionDate || new Date().toISOString().substring(0, 10)
      };
      db.transactions.push(created);
      db.undoStacks[reqUid] = db.undoStacks[reqUid] || [];
      db.undoStacks[reqUid].push({ actionType: 'ADD', transaction: { ...created } });
      recalcBudgets(db);
      saveDB(db);
      return jsonResp(201, created);
    }

    if (path.startsWith('/api/transactions/') && method === 'PUT') {
      const id = parseInt(path.split('/').pop(), 10);
      const reqUid = body.userId ? parseInt(body.userId, 10) : userId;
      const idx = db.transactions.findIndex(t => t.id === id && t.userId === reqUid);
      if (idx === -1) return jsonResp(404, null);
      const existing = db.transactions[idx];
      const prev = { ...existing };
      const catId = parseInt(body.categoryId || existing.categoryId, 10);
      const cat = DEFAULT_CATEGORIES.find(c => c.id === catId);
      existing.description = (body.description || existing.description).trim();
      existing.amount = parseFloat(body.amount);
      existing.type = body.type || existing.type;
      existing.categoryId = catId;
      existing.categoryName = cat ? cat.name : 'General';
      existing.paymentMethod = body.paymentMethod || existing.paymentMethod;
      existing.transactionDate = body.transactionDate || existing.transactionDate;
      db.undoStacks[reqUid] = db.undoStacks[reqUid] || [];
      db.undoStacks[reqUid].push({ actionType: 'EDIT', transaction: { ...existing }, previousState: prev });
      recalcBudgets(db);
      saveDB(db);
      return jsonResp(200, existing);
    }

    if (path.startsWith('/api/transactions/') && method === 'DELETE') {
      const id = parseInt(path.split('/').pop(), 10);
      const idx = db.transactions.findIndex(t => t.id === id && t.userId === userId);
      if (idx === -1) return jsonResp(404, { success: false });
      const [deleted] = db.transactions.splice(idx, 1);
      db.undoStacks[userId] = db.undoStacks[userId] || [];
      db.undoStacks[userId].push({ actionType: 'DELETE', transaction: deleted });
      recalcBudgets(db);
      saveDB(db);
      return jsonResp(200, { success: true });
    }

    if (path === '/api/undo' && method === 'POST') {
      const stack = db.undoStacks[userId] || [];
      if (stack.length === 0) {
        return jsonResp(200, { success: false, message: 'No actions available to undo.' });
      }
      const node = stack.pop();
      if (node.actionType === 'ADD') {
        const idx = db.transactions.findIndex(t => t.id === node.transaction.id);
        if (idx !== -1) db.transactions.splice(idx, 1);
      } else if (node.actionType === 'DELETE') {
        db.transactions.push(node.transaction);
      } else if (node.actionType === 'EDIT' && node.previousState) {
        const idx = db.transactions.findIndex(t => t.id === node.transaction.id);
        if (idx !== -1) db.transactions[idx] = node.previousState;
      }
      recalcBudgets(db);
      saveDB(db);
      return jsonResp(200, { success: true, message: 'Last action successfully reverted!' });
    }

    if (path === '/api/budgets' && method === 'GET') {
      return jsonResp(200, db.budgets.filter(b => b.userId === userId));
    }

    if (path === '/api/budgets' && method === 'POST') {
      const catId = parseInt(body.categoryId || 3, 10);
      const amount = parseFloat(body.amount);
      if (isNaN(amount) || amount <= 0) return jsonResp(400, { error: 'Budget amount must be positive.' });
      const cat = DEFAULT_CATEGORIES.find(c => c.id === catId);
      let b = db.budgets.find(x => x.userId === userId && x.categoryId === catId);
      if (b) {
        b.amount = amount;
      } else {
        const now = new Date();
        b = { id: db.nextBudgetId++, userId, categoryId: catId, categoryName: cat ? cat.name : 'General', amount, spent: 0, month: now.getMonth() + 1, year: now.getFullYear() };
        db.budgets.push(b);
      }
      recalcBudgets(db);
      saveDB(db);
      return jsonResp(200, b);
    }

    if (path === '/api/dsa/expression' && method === 'POST') {
      try {
        const result = evaluateExpression(body.expression || '0');
        return jsonResp(200, { expression: body.expression, result });
      } catch (e) {
        return jsonResp(400, { error: e.message });
      }
    }

    if (path === '/api/dsa/sort') {
      const algo = urlObj.searchParams.get('algo') || 'quick';
      const by = urlObj.searchParams.get('by') || 'amount';
      const order = urlObj.searchParams.get('order') || 'asc';
      const asc = order.toLowerCase() !== 'desc';
      const userTxs = db.transactions.filter(t => t.userId === userId);
      const res = sortTransactions(userTxs, algo, by, asc);
      return jsonResp(200, { ...res, sortBy: by, sortOrder: asc ? 'Ascending' : 'Descending' });
    }

    if (path === '/api/dsa/greedy') {
      const action = urlObj.searchParams.get('action') || 'optimize';
      if (action === 'notes') {
        const amt = parseFloat(urlObj.searchParams.get('amount') || '1850');
        return jsonResp(200, runGreedyNotes(amt));
      }
      const budget = parseFloat(urlObj.searchParams.get('budget') || '0');
      return jsonResp(200, runGreedyOptimize(db, userId, budget));
    }

    return jsonResp(404, { error: 'Not found' });
  };
})();
