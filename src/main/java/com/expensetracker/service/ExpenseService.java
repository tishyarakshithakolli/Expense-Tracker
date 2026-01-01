package com.expensetracker.service;

import com.expensetracker.model.Expense;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExpenseService {
    List<Expense> findByUserId(Long userId);

    List<Expense> findByUserIdAndCategory(Long userId, Long categoryId);

    List<Expense> findByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate);

    List<Expense> findByUserIdAndCategoryAndDateRange(Long userId, Long categoryId, LocalDate startDate,
            LocalDate endDate);

    Optional<Expense> findById(Long id);

    Expense save(Expense expense);

    void deleteById(Long id);
}
