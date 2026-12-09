/**
 * Main Application Logic
 * Coordinates UI views, REST API requests, Charts, and DSA State Sync.
 */

const App = {
  currentTab: 'dashboard',
  currentUser: null,
  transactions: [],
  categories: [],
  budgets: [],
  summary: {},

  init() {
    this.initTheme();
    this.checkAuth();
    this.initNavigation();
    this.initEvents();
    const dateInput = document.getElementById('tx-date-input');
    if (dateInput && !dateInput.value) {
      dateInput.value = new Date().toISOString().substring(0, 10);
    }
  },

  checkAuth() {
    const saved = localStorage.getItem('currentUser');
    if (saved) {
      try {
        this.currentUser = JSON.parse(saved);
        this.showDashboard();
      } catch (e) {
        this.showAuth();
      }
    } else {
      this.showAuth();
    }
  },

  getHeaders() {
    const headers = { 'Content-Type': 'application/json' };
    if (this.currentUser && this.currentUser.id) {
      headers['X-User-Id'] = String(this.currentUser.id);
    }
    return headers;
  },

  getUserParam() {
    return (this.currentUser && this.currentUser.id) ? `?userId=${this.currentUser.id}` : '';
  },

  showAuth() {
    const wrapper = document.getElementById('auth-wrapper');
    const appLayout = document.getElementById('app-layout');
    if (wrapper) wrapper.classList.remove('hidden');
    if (appLayout) appLayout.style.display = 'none';
  },

  showDashboard() {
    const wrapper = document.getElementById('auth-wrapper');
    const appLayout = document.getElementById('app-layout');
    if (wrapper) wrapper.classList.add('hidden');
    if (appLayout) appLayout.style.display = 'flex';

    if (this.currentUser) {
      const nameEl = document.getElementById('sidebar-user-name');
      const emailEl = document.getElementById('sidebar-user-email');
      const avatarEl = document.getElementById('sidebar-user-avatar');
      if (nameEl) nameEl.innerText = this.currentUser.name;
      if (emailEl) emailEl.innerText = this.currentUser.email;
      if (avatarEl) {
        const initials = this.currentUser.name
          .split(' ')
          .map(n => n[0])
          .join('')
          .toUpperCase()
          .substring(0, 2);
        avatarEl.innerText = initials || 'U';
      }
    }
    this.resetUIState();
    this.switchTab('dashboard');
    this.loadAllData();
  },

  resetUIState() {
    const searchEl = document.getElementById('tx-search-input');
    const topSearchEl = document.getElementById('topbar-search-input');
    const chip = document.getElementById('tx-sort-metrics-chip');
    const greedyInput = document.getElementById('greedy-budget-input');
    if (searchEl) searchEl.value = '';
    if (topSearchEl) topSearchEl.value = '';
    if (chip) {
      chip.style.display = 'none';
      chip.innerHTML = '';
    }
    if (greedyInput) greedyInput.value = '';
  },

  switchAuthTab(tab) {
    const isLogin = tab === 'login';
    document.getElementById('tab-btn-login')?.classList.toggle('active', isLogin);
    document.getElementById('tab-btn-register')?.classList.toggle('active', !isLogin);
    document.getElementById('auth-section-login')?.classList.toggle('active', isLogin);
    document.getElementById('auth-section-register')?.classList.toggle('active', !isLogin);
  },

  fillDemoLogin() {
    const emailInput = document.getElementById('login-email');
    const passInput = document.getElementById('login-password');
    if (emailInput) emailInput.value = 'mani@example.com';
    if (passInput) passInput.value = 'password123';
    this.showToast('Demo credentials autofilled!', 'info');
  },

  async handleLogin(e) {
    if (e) e.preventDefault();
    const email = document.getElementById('login-email')?.value.trim();
    const password = document.getElementById('login-password')?.value.trim();

    if (!email || !password) {
      alert('Please enter both email and password.');
      return;
    }

    try {
      const res = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password })
      });
      const data = await res.json();
      if (data.success) {
        this.currentUser = { id: data.id, name: data.name, email: data.email };
        localStorage.setItem('currentUser', JSON.stringify(this.currentUser));
        this.showToast(`Welcome back, ${data.name}!`, 'success');
        this.showDashboard();
      } else {
        alert(data.message || 'Login failed. Please check your credentials.');
      }
    } catch (err) {
      console.error('Login error:', err);
      alert('Network error while logging in.');
    }
  },

  async handleRegister(e) {
    if (e) e.preventDefault();
    const name = document.getElementById('reg-name')?.value.trim();
    const email = document.getElementById('reg-email')?.value.trim();
    const password = document.getElementById('reg-password')?.value.trim();
    const confirm = document.getElementById('reg-confirm')?.value.trim();

    if (!name || !email || !password) {
      alert('Please fill out all fields.');
      return;
    }
    if (password !== confirm) {
      alert('Passwords do not match.');
      return;
    }

    try {
      const res = await fetch('/api/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, email, password })
      });
      const data = await res.json();
      if (data.success) {
        this.currentUser = { id: data.id, name: data.name, email: data.email };
        localStorage.setItem('currentUser', JSON.stringify(this.currentUser));
        this.showToast(`Account created successfully! Welcome, ${data.name}!`, 'success');
        this.showDashboard();
      } else {
        alert(data.message || 'Failed to create account.');
      }
    } catch (err) {
      console.error('Registration error:', err);
      alert('Network error while registering account.');
    }
  },

  logout() {
    if (confirm('Are you sure you want to log out?')) {
      this.currentUser = null;
      this.transactions = [];
      this.budgets = [];
      this.summary = {};
      localStorage.removeItem('currentUser');
      this.resetUIState();
      this.showToast('Logged out successfully.', 'info');
      this.showAuth();
    }
  },

  // Theme Management
  initTheme() {
    const saved = localStorage.getItem('theme') || 'light';
    document.body.setAttribute('data-theme', saved);
    const themeBtn = document.getElementById('theme-toggle-btn');
    if (themeBtn) {
      themeBtn.innerHTML = saved === 'dark' ? '☀️' : '🌙';
    }
  },

  toggleTheme() {
    const current = document.body.getAttribute('data-theme') || 'light';
    const next = current === 'dark' ? 'light' : 'dark';
    document.body.setAttribute('data-theme', next);
    localStorage.setItem('theme', next);
    const themeBtn = document.getElementById('theme-toggle-btn');
    if (themeBtn) themeBtn.innerHTML = next === 'dark' ? '☀️' : '🌙';
    this.renderCharts();
  },

  // Navigation Tabs
  initNavigation() {
    const navItems = document.querySelectorAll('.nav-item');
    navItems.forEach(item => {
      item.addEventListener('click', (e) => {
        e.preventDefault();
        const tab = item.getAttribute('data-tab');
        if (!tab) return;
        this.switchTab(tab);
      });
    });

    // Mobile Sidebar Toggle
    const mobileBtn = document.getElementById('mobile-toggle-btn');
    const sidebar = document.querySelector('.sidebar');
    if (mobileBtn && sidebar) {
      mobileBtn.addEventListener('click', () => {
        sidebar.classList.toggle('open');
      });
    }
  },

  switchTab(tabId) {
    this.currentTab = tabId;
    document.querySelectorAll('.nav-item').forEach(el => {
      el.classList.toggle('active', el.getAttribute('data-tab') === tabId);
    });
    document.querySelectorAll('.tab-pane').forEach(el => {
      el.classList.toggle('active', el.id === `tab-${tabId}`);
    });

    const pageTitleMap = {
      dashboard: 'Financial Dashboard',
      transactions: 'Transaction Management',
      add: 'Add New Transaction',
      budget: 'Monthly Budget Planning',
      analytics: 'Spending Analytics'
    };
    const titleEl = document.getElementById('current-page-title');
    if (titleEl) titleEl.innerText = pageTitleMap[tabId] || 'Expense Tracker';

    // Refresh tab-specific views
    if (tabId === 'dashboard' || tabId === 'analytics') {
      setTimeout(() => this.renderCharts(), 50);
    } else if (tabId === 'budget') {
      setTimeout(() => {
        this.runGreedyOptimizer();
        this.calculateGreedyNotes();
      }, 50);
    }
  },

  async applyWorkflowSort() {
    const by = document.getElementById('tx-sort-by')?.value || 'amount';
    const algo = document.getElementById('tx-sort-algo')?.value || 'quick';
    const order = document.getElementById('tx-sort-order')?.value || 'asc';
    const chip = document.getElementById('tx-sort-metrics-chip');

    try {
      const userQuery = (this.currentUser && this.currentUser.id) ? `&userId=${this.currentUser.id}` : '';
      const headers = this.getHeaders();
      const res = await fetch(`/api/dsa/sort?algo=${algo}&by=${by}&order=${order}${userQuery}`, { headers });
      const data = await res.json();

      if (data && data.sortedList) {
        this.transactions = data.sortedList;
        this.renderTransactionsTable();

        if (chip) {
          const timeMs = (data.executionTimeNanos / 1000000).toFixed(4);
          chip.style.display = 'block';
          chip.innerHTML = `
            ⚡ <strong>Sorted Records:</strong> Sorted ${data.sortedList.length} records using 
            <span style="color:var(--primary); font-weight:700;">${data.algorithm}</span> 
            by <em>${data.sortBy} (${data.sortOrder})</em> in <strong>${timeMs} ms</strong> 
            | <strong>${data.comparisons} comparisons</strong>, <strong>${data.swaps} swaps/merges</strong> 
            | Complexity: <code>${data.timeComplexity}</code>
          `;
        }
        this.showToast(`Sorted via ${data.algorithm} (${data.comparisons} comparisons)`, 'success');
      }
    } catch (e) {
      console.error("Workflow sorting failed:", e);
    }
  },

  initEvents() {
    // Auth Forms
    const loginForm = document.getElementById('login-form');
    if (loginForm) {
      loginForm.addEventListener('submit', (e) => this.handleLogin(e));
    }

    const regForm = document.getElementById('register-form');
    if (regForm) {
      regForm.addEventListener('submit', (e) => this.handleRegister(e));
    }

    // Global Undo Button in Topbar
    const topUndoBtn = document.getElementById('topbar-undo-btn');
    if (topUndoBtn) {
      topUndoBtn.addEventListener('click', () => this.handleUndo());
    }

    // Theme Toggle Button
    const themeBtn = document.getElementById('theme-toggle-btn');
    if (themeBtn) {
      themeBtn.addEventListener('click', () => this.toggleTheme());
    }

    // Add Transaction Form
    const addForm = document.getElementById('add-transaction-form');
    if (addForm) {
      addForm.addEventListener('submit', (e) => {
        e.preventDefault();
        this.handleAddTransaction();
      });
    }

    // Sync Category Selection with Transaction Type
    const txTypeSelect = document.getElementById('tx-type-select');
    if (txTypeSelect) {
      txTypeSelect.addEventListener('change', () => this.syncDefaultCategoryForType());
    }

    // Budget Form
    const budgetForm = document.getElementById('budget-form');
    if (budgetForm) {
      budgetForm.addEventListener('submit', (e) => {
        e.preventDefault();
        this.handleSaveBudget();
      });
    }

    // Filter Controls
    const searchInput = document.getElementById('tx-search-input');
    const typeFilter = document.getElementById('tx-type-filter');
    const catFilter = document.getElementById('tx-cat-filter');

    if (searchInput) searchInput.addEventListener('input', () => this.renderTransactionsTable());
    if (typeFilter) typeFilter.addEventListener('change', () => this.renderTransactionsTable());
    if (catFilter) catFilter.addEventListener('change', () => this.renderTransactionsTable());

    // Expression helper in add form
    const evalBtn = document.getElementById('btn-eval-amount');
    if (evalBtn) {
      evalBtn.addEventListener('click', async () => {
        const expr = prompt('Enter arithmetic expression (e.g. 500 + 200 * 2):', '500 + 200 * 2');
        if (expr) {
          try {
            const res = await fetch('/api/dsa/expression', {
              method: 'POST',
              headers: { 'Content-Type': 'application/json' },
              body: JSON.stringify({ expression: expr })
            });
            const data = await res.json();
            if (!data.error) {
              document.getElementById('tx-amount-input').value = data.result;
              this.showToast(`Calculated amount: ₹${data.result}`, 'success');
            } else {
              this.showToast(data.error || 'Invalid arithmetic expression', 'error');
            }
          } catch (e) {
            alert('Failed to evaluate expression');
          }
        }
      });
    }
  },

  async loadAllData() {
    try {
      const uParam = this.getUserParam();
      const headers = this.getHeaders();
      const [sumRes, txRes, catRes, budRes] = await Promise.all([
        fetch(`/api/summary${uParam}`, { headers }).then(r => r.json()),
        fetch(`/api/transactions${uParam}`, { headers }).then(r => r.json()),
        fetch('/api/categories').then(r => r.json()),
        fetch(`/api/budgets${uParam}`, { headers }).then(r => r.json())
      ]);

      this.summary = sumRes || {};
      this.transactions = Array.isArray(txRes) ? txRes : [];
      this.categories = Array.isArray(catRes) ? catRes : [];
      this.budgets = Array.isArray(budRes) ? budRes : [];

      this.updateKPIs();
      this.populateCategoryDropdowns();
      this.renderTransactionsTable();
      this.renderBudgets();
      this.renderCharts();
      this.renderAnalytics();
    } catch (e) {
      console.error('Error loading initial data:', e);
    }
  },

  updateKPIs() {
    const s = this.summary;
    const fmt = (n) => '₹' + Math.round(n || 0).toLocaleString('en-IN');

    document.getElementById('kpi-balance').innerText = fmt(s.balance);
    document.getElementById('kpi-income').innerText = fmt(s.totalIncome);
    document.getElementById('kpi-expense').innerText = fmt(s.totalExpenses);
    document.getElementById('kpi-remaining-budget').innerText = fmt(s.remainingBudget);
    document.getElementById('kpi-savings-rate').innerText = (s.savingsRate || 0).toFixed(1) + '%';
  },

  populateCategoryDropdowns() {
    const selects = [
      document.getElementById('tx-category-select'),
      document.getElementById('tx-cat-filter'),
      document.getElementById('edit-category-select'),
      document.getElementById('budget-category-select')
    ];

    selects.forEach(sel => {
      if (!sel) return;
      const isFilter = sel.id.includes('filter');
      const isBudget = sel.id === 'budget-category-select';
      sel.innerHTML = isFilter ? '<option value="ALL">All Categories</option>' : '';
      this.categories.forEach(c => {
        if (isBudget && c.type !== 'EXPENSE') return;
        sel.innerHTML += `<option value="${c.id}">${c.name}${isBudget ? '' : ' (' + c.type + ')'}</option>`;
      });
    });
    this.syncDefaultCategoryForType();
  },

  syncDefaultCategoryForType() {
    const typeEl = document.getElementById('tx-type-select');
    const catEl = document.getElementById('tx-category-select');
    if (!typeEl || !catEl || !this.categories.length) return;
    const match = this.categories.find(c => c.type === typeEl.value);
    if (match) {
      catEl.value = String(match.id);
    }
  },

  renderTransactionsTable() {
    const tbody = document.getElementById('transactions-table-body');
    const recentBody = document.getElementById('recent-transactions-body');
    if (!tbody) return;

    const query = (document.getElementById('tx-search-input')?.value || '').toLowerCase();
    const type = document.getElementById('tx-type-filter')?.value || 'ALL';
    const cat = document.getElementById('tx-cat-filter')?.value || 'ALL';

    const filtered = this.transactions.filter(t => {
      const matchQuery = (t.description || '').toLowerCase().includes(query) || (t.categoryName || '').toLowerCase().includes(query);
      const matchType = type === 'ALL' || t.type === type;
      const matchCat = cat === 'ALL' || String(t.categoryId) === cat;
      return matchQuery && matchType && matchCat;
    });

    tbody.innerHTML = '';
    if (filtered.length === 0) {
      tbody.innerHTML = `
        <tr>
          <td colspan="7" style="text-align:center; padding:36px 16px; color:var(--text-muted);">
            <div style="font-size:24px; margin-bottom:8px;">📊</div>
            <strong style="color:var(--text-primary); font-size:15px;">No transactions recorded yet</strong>
            <p style="margin:6px 0 14px; font-size:13px;">Start by logging your daily expenses or income records.</p>
            <button class="btn-primary" style="margin:0 auto;" onclick="App.switchTab('add')">+ Add Transaction</button>
          </td>
        </tr>
      `;
    } else {
      filtered.forEach(t => {
        tbody.innerHTML += `
          <tr>
            <td>#${t.id}</td>
            <td>${t.transactionDate}</td>
            <td><strong>${t.description}</strong></td>
            <td><span class="badge" style="background:var(--bg-tertiary); color:var(--text-secondary); padding:4px 8px; border-radius:6px;">${t.categoryName}</span></td>
            <td><span class="badge-type ${t.type === 'INCOME' ? 'badge-income' : 'badge-expense'}">${t.type}</span></td>
            <td class="${t.type === 'INCOME' ? 'amount-income' : 'amount-expense'}">₹${t.amount.toFixed(2)}</td>
            <td>
              <div class="table-actions">
                <button class="btn-action" onclick="App.openEditModal(${t.id})">Edit</button>
                <button class="btn-action delete" onclick="App.handleDeleteTransaction(${t.id})">Delete</button>
              </div>
            </td>
          </tr>
        `;
      });
    }

    // Populate Recent Transactions on Dashboard (First 5 items)
    if (recentBody) {
      recentBody.innerHTML = '';
      if (this.transactions.length === 0) {
        recentBody.innerHTML = `
          <tr>
            <td colspan="4" style="text-align:center; padding:28px 12px; color:var(--text-muted); font-size:13px;">
              No recent transactions recorded. Click <strong>+ Add Transaction</strong> to record your first expense or income.
            </td>
          </tr>
        `;
      } else {
        this.transactions.slice(0, 5).forEach(t => {
          recentBody.innerHTML += `
            <tr>
              <td><strong>${t.description}</strong><br><small style="color:var(--text-muted);">${t.transactionDate}</small></td>
              <td>${t.categoryName}</td>
              <td class="${t.type === 'INCOME' ? 'amount-income' : 'amount-expense'}">₹${t.amount.toFixed(2)}</td>
              <td>
                <button class="btn-action delete" onclick="App.handleDeleteTransaction(${t.id})">Delete</button>
              </td>
            </tr>
          `;
        });
      }
    }
  },

  renderBudgets() {
    const progressContainer = document.getElementById('budget-progress-container');
    const cardsContainer = document.getElementById('budget-cards-container');
    const breakdownContainer = document.getElementById('budget-breakdown-container');

    const emptyMsg = `
      <div style="text-align:center; padding:28px 12px; color:var(--text-muted); font-size:13px; grid-column:1/-1;">
        No active category budgets yet. Budgets will automatically track as you add categorized expenses.
      </div>
    `;

    if (!this.budgets || this.budgets.length === 0) {
      if (progressContainer) progressContainer.innerHTML = emptyMsg;
      if (cardsContainer) cardsContainer.innerHTML = emptyMsg;
      if (breakdownContainer) breakdownContainer.innerHTML = emptyMsg;
      return;
    }

    let progressHtml = '';
    let cardsHtml = '';

    this.budgets.forEach(b => {
      const pct = b.amount > 0 ? Math.min(100, Math.round((b.spent / b.amount) * 100)) : 0;
      let colorCls = 'progress-safe';
      if (pct >= 90) colorCls = 'progress-danger';
      else if (pct >= 70) colorCls = 'progress-warning';

      const itemHtml = `
        <div class="budget-item">
          <div class="budget-info">
            <strong>${b.categoryName}</strong>
            <span>₹${Math.round(b.spent).toLocaleString('en-IN')} / ₹${Math.round(b.amount).toLocaleString('en-IN')} (${pct}%)</span>
          </div>
          <div class="progress-track">
            <div class="progress-fill ${colorCls}" style="width: ${pct}%;"></div>
          </div>
        </div>
      `;
      progressHtml += itemHtml;

      cardsHtml += `
        <div class="kpi-card budget">
          <span class="kpi-title">${b.categoryName}</span>
          <div class="kpi-value">₹${Math.round(b.amount).toLocaleString('en-IN')}</div>
          <div class="kpi-subtext">Spent: ₹${Math.round(b.spent).toLocaleString('en-IN')} (${pct}%)</div>
        </div>
      `;
    });

    if (progressContainer) progressContainer.innerHTML = progressHtml;
    if (cardsContainer) cardsContainer.innerHTML = cardsHtml;
    if (breakdownContainer) breakdownContainer.innerHTML = progressHtml;
  },

  renderCharts() {
    // 1. Doughnut Chart for Category Spending
    const catMap = {};
    this.transactions.filter(t => t.type === 'EXPENSE').forEach(t => {
      catMap[t.categoryName] = (catMap[t.categoryName] || 0) + t.amount;
    });
    Charts.renderDoughnut('category-doughnut-chart', catMap);
    Charts.renderDoughnut('analytics-doughnut-chart', catMap);

    // 2. Bar Chart for Monthly Income vs Expense
    const totalIncome = this.summary.totalIncome || 0;
    const totalExpenses = this.summary.totalExpenses || 0;
    Charts.renderBarChart('monthly-bar-chart', totalIncome, totalExpenses);
    Charts.renderBarChart('analytics-bar-chart', totalIncome, totalExpenses);

    // 3. Line Chart for Spending Trend (if canvas present)
    Charts.renderTrendLine('spending-trend-chart', this.transactions);
  },

  renderAnalytics() {
    const s = this.summary;
    const fmt = (n) => '₹' + Math.round(n || 0).toLocaleString('en-IN');

    const highEl = document.getElementById('stat-highest-expense');
    const lowEl = document.getElementById('stat-lowest-expense');
    const avgEl = document.getElementById('stat-avg-expense');
    const maxCatEl = document.getElementById('stat-max-category');

    if (highEl) highEl.innerText = fmt(s.highestExpense);
    if (lowEl) lowEl.innerText = fmt(s.lowestExpense);
    if (avgEl) avgEl.innerText = fmt(s.averageExpense);
    if (maxCatEl) maxCatEl.innerText = `${s.maxSpendingCategory} (${fmt(s.maxCategoryAmount)})`;
  },

  // Add Transaction Handler
  async handleAddTransaction() {
    const desc = document.getElementById('tx-desc-input').value.trim();
    const amount = parseFloat(document.getElementById('tx-amount-input').value);
    const type = document.getElementById('tx-type-select').value;
    const catId = parseInt(document.getElementById('tx-category-select').value);
    const payment = document.getElementById('tx-payment-select').value;
    const date = document.getElementById('tx-date-input').value;

    if (!desc || isNaN(amount) || amount <= 0) {
      alert('Please provide valid description and positive amount.');
      return;
    }

    try {
      const res = await fetch('/api/transactions', {
        method: 'POST',
        headers: this.getHeaders(),
        body: JSON.stringify({
          userId: this.currentUser ? this.currentUser.id : 1,
          description: desc,
          amount: amount,
          type: type,
          categoryId: catId,
          paymentMethod: payment,
          transactionDate: date
        })
      });

      if (res.ok) {
        this.showToast('Transaction recorded successfully!', 'success');
        document.getElementById('add-transaction-form').reset();
        document.getElementById('tx-date-input').value = new Date().toISOString().substring(0, 10);
        await this.loadAllData();
        this.switchTab('transactions');
      }
    } catch (e) {
      console.error('Failed to add transaction:', e);
    }
  },

  // Delete Transaction Handler
  async handleDeleteTransaction(id) {
    if (!confirm(`Are you sure you want to delete transaction #${id}?`)) return;

    try {
      const res = await fetch(`/api/transactions/${id}${this.getUserParam()}`, {
        method: 'DELETE',
        headers: this.getHeaders()
      });
      if (res.ok) {
        this.showToast(`Transaction #${id} deleted successfully!`, 'success');
        await this.loadAllData();
      }
    } catch (e) {
      console.error('Failed to delete transaction:', e);
    }
  },

  // Undo Last Action Handler
  async handleUndo() {
    try {
      const res = await fetch(`/api/undo${this.getUserParam()}`, {
        method: 'POST',
        headers: this.getHeaders()
      });
      const data = await res.json();
      if (data.success) {
        this.showToast(data.message, 'success');
        await this.loadAllData();
      } else {
        this.showToast(data.message || 'No actions to undo', 'error');
      }
    } catch (e) {
      console.error('Undo request failed:', e);
    }
  },

  // Process next bill from Queue
  async processQueueBill() {
    try {
      const res = await fetch('/api/queue/process', { method: 'POST', headers: this.getHeaders() });
      const data = await res.json();
      if (data.success) {
        this.showToast(`Processed scheduled bill: ${data.processed.description} (₹${data.processed.amount})`, 'success');
        await this.loadAllData();
      } else {
        this.showToast('Scheduled queue is currently empty.', 'error');
      }
    } catch (e) {
      console.error('Failed to process bill from queue:', e);
    }
  },

  // Edit Modal Handler
  openEditModal(id) {
    const t = this.transactions.find(x => x.id === id);
    if (!t) return;

    document.getElementById('edit-tx-id').value = t.id;
    document.getElementById('edit-desc-input').value = t.description;
    document.getElementById('edit-amount-input').value = t.amount;
    document.getElementById('edit-type-select').value = t.type;
    document.getElementById('edit-category-select').value = t.categoryId;
    document.getElementById('edit-payment-select').value = t.paymentMethod;
    document.getElementById('edit-date-input').value = t.transactionDate;

    document.getElementById('edit-modal').classList.add('active');
  },

  closeEditModal() {
    document.getElementById('edit-modal').classList.remove('active');
  },

  async handleSaveEdit() {
    const id = document.getElementById('edit-tx-id').value;
    const desc = document.getElementById('edit-desc-input').value;
    const amount = parseFloat(document.getElementById('edit-amount-input').value);
    const type = document.getElementById('edit-type-select').value;
    const catId = parseInt(document.getElementById('edit-category-select').value);
    const payment = document.getElementById('edit-payment-select').value;
    const date = document.getElementById('edit-date-input').value;

    try {
      const res = await fetch(`/api/transactions/${id}${this.getUserParam()}`, {
        method: 'PUT',
        headers: this.getHeaders(),
        body: JSON.stringify({
          userId: this.currentUser ? this.currentUser.id : 1,
          description: desc,
          amount: amount,
          type: type,
          categoryId: catId,
          paymentMethod: payment,
          transactionDate: date
        })
      });

      if (res.ok) {
        this.closeEditModal();
        this.showToast(`Transaction #${id} updated successfully!`, 'success');
        await this.loadAllData();
      }
    } catch (e) {
      console.error('Failed to edit transaction:', e);
    }
  },

  async handleSaveBudget() {
    const categoryId = parseInt(document.getElementById('budget-category-select')?.value || '3');
    const amount = parseFloat(document.getElementById('budget-amount-input')?.value || '0');
    if (isNaN(amount) || amount <= 0) {
      this.showToast('Please enter a valid positive budget limit.', 'error');
      return;
    }

    try {
      const res = await fetch(`/api/budgets${this.getUserParam()}`, {
        method: 'POST',
        headers: this.getHeaders(),
        body: JSON.stringify({ categoryId, amount })
      });
      if (res.ok) {
        document.getElementById('budget-amount-input').value = '';
        this.showToast('Category budget updated successfully!', 'success');
        await this.loadAllData();
      } else {
        this.showToast('Failed to update budget.', 'error');
      }
    } catch (e) {
      console.error('Budget save failed:', e);
    }
  },

  // Greedy Algorithm Methods
  async runGreedyOptimizer(notify = false) {
    const customBudget = parseFloat(document.getElementById('greedy-budget-input')?.value || '0');
    try {
      const uParam = this.currentUser && this.currentUser.id ? `&userId=${this.currentUser.id}` : '';
      const url = `/api/dsa/greedy?action=optimize&budget=${customBudget || 0}${uParam}`;
      const res = await fetch(url, { headers: this.getHeaders() });
      if (!res.ok) throw new Error('Failed to run greedy optimizer');
      const data = await res.json();

      const allocatedEl = document.getElementById('greedy-allocated-val');
      const allocatedSub = document.getElementById('greedy-allocated-sub');
      const utilityEl = document.getElementById('greedy-utility-val');
      const tbody = document.getElementById('greedy-results-tbody');

      if (allocatedEl) allocatedEl.innerText = `₹${Math.round(data.totalAllocated || 0).toLocaleString('en-IN')}`;
      if (allocatedSub) allocatedSub.innerText = `Target Budget: ₹${Math.round(data.budgetLimit || 0).toLocaleString('en-IN')}`;
      if (utilityEl) utilityEl.innerText = `${data.totalUtilityScore || 0} pts`;

      if (tbody) {
        const allItems = [...(data.fundedItems || []), ...(data.deferredItems || [])];
        if (allItems.length === 0) {
          tbody.innerHTML = `<tr><td colspan="6" style="text-align:center; padding:18px; color:var(--text-muted);">No expenses recorded yet. Add transactions first to optimize your budget.</td></tr>`;
          return;
        }

        tbody.innerHTML = allItems.map(item => {
          const isFunded = item.status && item.status.includes('Fully Funded');
          const isPartial = item.status && item.status.includes('Partially Funded');
          const badgeColor = isFunded ? 'var(--income)' : (isPartial ? '#f59e0b' : '#ef4444');
          const badgeBg = isFunded ? 'rgba(16,185,129,0.1)' : (isPartial ? 'rgba(245,158,11,0.1)' : 'rgba(239,68,68,0.1)');

          return `
            <tr>
              <td><strong>${item.name}</strong></td>
              <td><span class="badge" style="background:var(--bg-tertiary);">${item.category}</span></td>
              <td>₹${Math.round(item.cost).toLocaleString('en-IN')}</td>
              <td><span style="font-weight:600;">${item.priority}/10</span></td>
              <td><code>${item.ratio}</code></td>
              <td>
                <span class="badge" style="color:${badgeColor}; background:${badgeBg}; font-weight:600; padding:4px 8px; border-radius:6px;">
                  ${item.status} (₹${Math.round(item.allocated).toLocaleString('en-IN')})
                </span>
              </td>
            </tr>
          `;
        }).join('');
      }

      if (notify) {
        this.showToast(`Greedy budget optimization completed! (${data.fundedCount} items funded)`, 'success');
      }
    } catch (e) {
      console.error(e);
      if (notify) this.showToast('Could not run greedy optimization.', 'error');
    }
  },

  async calculateGreedyNotes() {
    const amount = parseFloat(document.getElementById('greedy-notes-input')?.value || '1850');
    if (isNaN(amount) || amount <= 0) {
      this.showToast('Please enter a valid amount', 'warning');
      return;
    }

    try {
      const res = await fetch(`/api/dsa/greedy?action=notes&amount=${amount}`, { headers: this.getHeaders() });
      if (!res.ok) throw new Error('Failed to calculate notes');
      const data = await res.json();

      const display = document.getElementById('greedy-notes-display');
      if (display && data.breakdown) {
        if (data.breakdown.length === 0) {
          display.innerHTML = '<span>No notes needed.</span>';
          return;
        }
        display.innerHTML = `
          <div style="width:100%; margin-bottom:6px; font-weight:600; color:var(--text-primary);">
            Minimal Currency Breakdown (${data.totalNotes} total notes/coins):
          </div>
          ${data.breakdown.map(n => `
            <span class="badge" style="background:var(--bg-tertiary); border:1px solid var(--border-color); padding:6px 10px; font-size:12px;">
              <strong>₹${n.denomination}</strong> × ${n.count} (= ₹${n.subtotal})
            </span>
          `).join('')}
        `;
      }
    } catch (e) {
      console.error(e);
    }
  },

  showToast(message, type = 'info') {
    const container = document.getElementById('toast-container');
    if (!container) return;
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerHTML = `<span>${message}</span>`;
    container.appendChild(toast);
    setTimeout(() => {
      toast.style.opacity = '0';
      setTimeout(() => toast.remove(), 300);
    }, 3500);
  }
};

window.addEventListener('DOMContentLoaded', () => {
  App.init();
});
