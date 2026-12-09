/**
 * Lightweight Canvas Charting Engine
 * Zero-dependency modern SVG/Canvas rendering for financial analytics:
 * - Category Expense Doughnut Chart
 * - Monthly Income vs Expense Bar Chart
 * - Daily Spending Trend Line Chart
 */

const Charts = {
  // 1. Doughnut Chart for Category Breakdown
  renderDoughnut(canvasId, dataMap) {
    const canvas = document.getElementById(canvasId);
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    const width = canvas.width = canvas.parentElement.clientWidth;
    if (!width || width <= 0) return;
    const height = canvas.height = 240;

    ctx.clearRect(0, 0, width, height);

    const labels = Object.keys(dataMap);
    const values = Object.values(dataMap);
    const total = values.reduce((a, b) => a + b, 0);

    if (total === 0) {
      ctx.fillStyle = "#94a3b8";
      ctx.font = "14px sans-serif";
      ctx.textAlign = "center";
      ctx.fillText("No expense data recorded", width / 2, height / 2);
      return;
    }

    const colors = [
      "#ef4444", "#f59e0b", "#3b82f6", "#8b5cf6", 
      "#ec4899", "#10b981", "#6366f1", "#14b8a6"
    ];

    const isNarrow = width < 360;
    const centerX = isNarrow ? width / 2 : Math.min(width * 0.28, 105);
    const centerY = isNarrow ? 75 : height / 2;
    const radius = isNarrow ? 56 : Math.min(centerX - 12, centerY - 18, 86);
    const innerRadius = radius * 0.58;

    let startAngle = -Math.PI / 2;

    values.forEach((val, i) => {
      const sliceAngle = (val / total) * 2 * Math.PI;
      ctx.beginPath();
      ctx.arc(centerX, centerY, radius, startAngle, startAngle + sliceAngle);
      ctx.arc(centerX, centerY, innerRadius, startAngle + sliceAngle, startAngle, true);
      ctx.closePath();
      ctx.fillStyle = colors[i % colors.length];
      ctx.fill();
      startAngle += sliceAngle;
    });

    // Center Text (Total Expenses)
    ctx.fillStyle = document.body.getAttribute('data-theme') === 'dark' ? '#f8fafc' : '#0f172a';
    ctx.font = isNarrow ? "bold 13px sans-serif" : "bold 15px sans-serif";
    ctx.textAlign = "center";
    ctx.fillText("₹" + Math.round(total).toLocaleString('en-IN'), centerX, centerY + 5);

    // Responsive Legend (Below for narrow canvases, Right for wide canvases)
    ctx.textAlign = "left";
    ctx.font = "12px sans-serif";
    const textColor = document.body.getAttribute('data-theme') === 'dark' ? '#cbd5e1' : '#475569';

    if (isNarrow) {
      const colW = width / 2;
      let rowY = 158;
      labels.slice(0, 6).forEach((label, i) => {
        const col = i % 2;
        const x = col * colW + 8;
        const y = rowY + Math.floor(i / 2) * 22;
        ctx.fillStyle = colors[i % colors.length];
        ctx.fillRect(x, y - 9, 10, 10);
        ctx.fillStyle = textColor;
        const pct = Math.round((values[i] / total) * 100);
        const shortLabel = label.length > 12 ? label.slice(0, 11) + '…' : label;
        ctx.fillText(`${shortLabel} ${pct}%`, x + 14, y);
      });
    } else {
      const legendX = centerX + radius + 24;
      const maxLegendWidth = Math.max(80, width - legendX - 24);
      let legendY = 42;
      labels.slice(0, 6).forEach((label, i) => {
        ctx.fillStyle = colors[i % colors.length];
        ctx.fillRect(legendX, legendY - 9, 10, 10);
        ctx.fillStyle = textColor;
        const pct = Math.round((values[i] / total) * 100);
        let text = `${label} (${pct}%)`;
        while (ctx.measureText(text).width > maxLegendWidth && label.length > 5) {
          label = label.slice(0, -1);
          text = `${label}… (${pct}%)`;
        }
        ctx.fillText(text, legendX + 16, legendY);
        legendY += 26;
      });
    }
  },

  // 2. Bar Chart for Monthly Income vs Expense
  renderBarChart(canvasId, income, expense) {
    const canvas = document.getElementById(canvasId);
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    const width = canvas.width = canvas.parentElement.clientWidth;
    if (!width || width <= 0) return;
    const height = canvas.height = 240;

    ctx.clearRect(0, 0, width, height);

    const isDark = document.body.getAttribute('data-theme') === 'dark';
    const textColor = isDark ? '#94a3b8' : '#475569';
    const maxVal = Math.max(income, expense, 1000) * 1.25;

    const barWidth = 45;
    const chartBottom = height - 40;
    const chartHeight = height - 80;

    // Grid line
    ctx.strokeStyle = isDark ? '#242f49' : '#e2e8f0';
    ctx.lineWidth = 1;
    ctx.beginPath();
    ctx.moveTo(30, chartBottom);
    ctx.lineTo(width - 20, chartBottom);
    ctx.stroke();

    // Income Bar
    const incomeHeight = (income / maxVal) * chartHeight;
    const incomeX = width * 0.32;
    ctx.fillStyle = "#10b981";
    ctx.beginPath();
    ctx.roundRect(incomeX, chartBottom - incomeHeight, barWidth, incomeHeight, [6, 6, 0, 0]);
    ctx.fill();

    // Income Label
    ctx.fillStyle = textColor;
    ctx.font = "12px sans-serif";
    ctx.textAlign = "center";
    ctx.fillText("Income", incomeX + barWidth / 2, chartBottom + 20);
    ctx.fillText("₹" + Math.round(income).toLocaleString('en-IN'), incomeX + barWidth / 2, chartBottom - incomeHeight - 10);

    // Expense Bar
    const expenseHeight = (expense / maxVal) * chartHeight;
    const expenseX = width * 0.58;
    ctx.fillStyle = "#ef4444";
    ctx.beginPath();
    ctx.roundRect(expenseX, chartBottom - expenseHeight, barWidth, expenseHeight, [6, 6, 0, 0]);
    ctx.fill();

    // Expense Label
    ctx.fillStyle = textColor;
    ctx.fillText("Expense", expenseX + barWidth / 2, chartBottom + 20);
    ctx.fillText("₹" + Math.round(expense).toLocaleString('en-IN'), expenseX + barWidth / 2, chartBottom - expenseHeight - 10);
  },

  // 3. Line Chart for Spending Trend
  renderTrendLine(canvasId, transactions) {
    const canvas = document.getElementById(canvasId);
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    const width = canvas.width = canvas.parentElement.clientWidth;
    if (!width || width <= 0) return;
    const height = canvas.height = 240;

    ctx.clearRect(0, 0, width, height);
    const isDark = document.body.getAttribute('data-theme') === 'dark';

    // Group expenses by date
    const dateMap = {};
    transactions
      .filter(t => t.type === 'EXPENSE')
      .forEach(t => {
        const d = t.transactionDate.substring(5); // MM-DD
        dateMap[d] = (dateMap[d] || 0) + t.amount;
      });

    const dates = Object.keys(dateMap).slice(-7);
    if (dates.length < 2) {
      ctx.fillStyle = "#94a3b8";
      ctx.font = "13px sans-serif";
      ctx.textAlign = "center";
      ctx.fillText("Need at least 2 days of expenses to plot trend", width / 2, height / 2);
      return;
    }

    const values = dates.map(d => dateMap[d]);
    const maxVal = Math.max(...values, 100) * 1.3;
    const chartBottom = height - 40;
    const chartTop = 30;
    const chartHeight = chartBottom - chartTop;

    const stepX = (width - 60) / (dates.length - 1);

    // Draw Line
    ctx.strokeStyle = "#6366f1";
    ctx.lineWidth = 3;
    ctx.beginPath();

    const points = [];
    dates.forEach((d, i) => {
      const x = 30 + i * stepX;
      const y = chartBottom - (values[i] / maxVal) * chartHeight;
      points.push({ x, y, val: values[i], date: d });
      if (i === 0) ctx.moveTo(x, y);
      else ctx.lineTo(x, y);
    });
    ctx.stroke();

    // Draw Points & Labels
    points.forEach(p => {
      ctx.fillStyle = "#ffffff";
      ctx.strokeStyle = "#4f46e5";
      ctx.lineWidth = 2;
      ctx.beginPath();
      ctx.arc(p.x, p.y, 4, 0, Math.PI * 2);
      ctx.fill();
      ctx.stroke();

      ctx.fillStyle = isDark ? '#cbd5e1' : '#64748b';
      ctx.font = "11px sans-serif";
      ctx.textAlign = "center";
      ctx.fillText(p.date, p.x, chartBottom + 18);
    });
  }
};
