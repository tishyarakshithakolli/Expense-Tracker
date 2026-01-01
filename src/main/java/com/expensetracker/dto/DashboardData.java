package com.expensetracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardData {
    private BigDecimal totalBalance;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal currentMonthExpense;
    private BigDecimal currentMonthIncome;

    // For Charts
    private Map<String, BigDecimal> monthlyStats;
    private List<CategoryStat> categoryStats;

    // For Insights
    private List<String> insights;
}
