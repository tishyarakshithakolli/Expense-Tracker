package com.expensetracker.service;

import com.expensetracker.dto.CategoryStat;
import com.expensetracker.dto.DashboardData;
import com.expensetracker.model.Expense;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AnalyticsService {

    @PersistenceContext
    private EntityManager entityManager;

    public DashboardData getDashboardData(Long userId) {
        DashboardData data = new DashboardData();
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        LocalDate endOfMonth = now.plusMonths(1).withDayOfMonth(1).minusDays(1);

        // 1. Calculate All Time Totals
        BigDecimal totalIncome = calculateTotalIncome(userId, null, null);
        BigDecimal totalExpense = calculateTotalExpense(userId, null, null);
        data.setTotalIncome(totalIncome);
        data.setTotalExpense(totalExpense);
        data.setTotalBalance(totalIncome.subtract(totalExpense));

        // 2. Current Month Totals
        BigDecimal currentMonthIncome = calculateTotalIncome(userId, startOfMonth, endOfMonth);
        BigDecimal currentMonthExpense = calculateTotalExpense(userId, startOfMonth, endOfMonth);
        data.setCurrentMonthIncome(currentMonthIncome);
        data.setCurrentMonthExpense(currentMonthExpense);

        // 3. Category Stats (For Current Month)
        List<CategoryStat> catStats = getCategoryStats(userId, startOfMonth, endOfMonth, currentMonthExpense);
        data.setCategoryStats(catStats);

        // 4. Monthly Budget/Trend (Last 6 Months)
        Map<String, BigDecimal> monthlyStats = getMonthlyStats(userId);
        data.setMonthlyStats(monthlyStats);

        // 5. Insights
        List<String> insights = generateInsights(userId, currentMonthExpense, catStats);
        data.setInsights(insights);

        return data;
    }

    private BigDecimal calculateTotalExpense(Long userId, LocalDate start, LocalDate end) {
        StringBuilder sb = new StringBuilder("SELECT SUM(e.amount) FROM Expense e WHERE e.user.id = :uid");
        if (start != null && end != null) {
            sb.append(" AND e.date BETWEEN :start AND :end");
        }
        Query q = entityManager.createQuery(sb.toString());
        q.setParameter("uid", userId);
        if (start != null && end != null) {
            q.setParameter("start", start);
            q.setParameter("end", end);
        }
        Object result = q.getSingleResult();
        return result != null ? (BigDecimal) result : BigDecimal.ZERO;
    }

    private BigDecimal calculateTotalIncome(Long userId, LocalDate start, LocalDate end) {
        StringBuilder sb = new StringBuilder("SELECT SUM(i.amount) FROM Income i WHERE i.user.id = :uid");
        if (start != null && end != null) {
            sb.append(" AND i.date BETWEEN :start AND :end");
        }
        Query q = entityManager.createQuery(sb.toString());
        q.setParameter("uid", userId);
        if (start != null && end != null) {
            q.setParameter("start", start);
            q.setParameter("end", end);
        }
        Object result = q.getSingleResult();
        return result != null ? (BigDecimal) result : BigDecimal.ZERO;
    }

    private List<CategoryStat> getCategoryStats(Long userId, LocalDate start, LocalDate end, BigDecimal totalExp) {
        Query q = entityManager.createQuery(
                "SELECT e.category.name, SUM(e.amount) FROM Expense e " +
                        "WHERE e.user.id = :uid AND e.date BETWEEN :start AND :end " +
                        "GROUP BY e.category.name ORDER BY SUM(e.amount) DESC");
        q.setParameter("uid", userId);
        q.setParameter("start", start);
        q.setParameter("end", end);

        List<Object[]> results = q.getResultList();
        List<CategoryStat> stats = new ArrayList<>();

        for (Object[] row : results) {
            String name = (String) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            Double percentage = totalExp.compareTo(BigDecimal.ZERO) > 0
                    ? amount.divide(totalExp, 4, RoundingMode.HALF_UP).doubleValue() * 100
                    : 0.0;
            stats.add(new CategoryStat(name, amount, percentage));
        }
        return stats;
    }

    private Map<String, BigDecimal> getMonthlyStats(Long userId) {
        // Last 6 months trend
        Map<String, BigDecimal> map = new LinkedHashMap<>();

        // This query relies on database functions, keeping it simple JPA is safer to
        // iterate java-side for recent months
        // But for efficiency let's try standard group by logic assuming standard SQL
        // support or use year/month extraction
        // Simplified: Loop last 6 months in Java and query range (N+1 queries but safe
        // across DBs)

        YearMonth current = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth target = current.minusMonths(i);
            LocalDate start = target.atDay(1);
            LocalDate end = target.atEndOfMonth();
            BigDecimal val = calculateTotalExpense(userId, start, end);
            map.put(target.getMonth().name() + " " + target.getYear(), val);
        }
        return map;
    }

    private List<String> generateInsights(Long userId, BigDecimal currentMonthTotal, List<CategoryStat> catStats) {
        List<String> insights = new ArrayList<>();

        // Compare with previous month
        LocalDate prevStart = LocalDate.now().minusMonths(1).withDayOfMonth(1);
        LocalDate prevEnd = LocalDate.now().minusMonths(1).withDayOfMonth(1).plusMonths(1).minusDays(1);
        BigDecimal prevTotal = calculateTotalExpense(userId, prevStart, prevEnd);

        if (prevTotal.compareTo(BigDecimal.ZERO) > 0) {
            if (currentMonthTotal.compareTo(prevTotal) > 0) {
                BigDecimal diff = currentMonthTotal.subtract(prevTotal);
                double percent = diff.divide(prevTotal, 2, RoundingMode.HALF_UP).doubleValue() * 100;
                insights.add("Spending Alert: You spent " + percent + "% more than last month.");
            } else if (currentMonthTotal.compareTo(prevTotal) < 0) {
                insights.add("Great job! Spending is lower than last month.");
            }
        }

        if (!catStats.isEmpty()) {
            CategoryStat top = catStats.get(0);
            insights.add("Top Category: " + top.getCategoryName() + " (" + top.getAmount() + ")");
        }

        return insights;
    }
}
