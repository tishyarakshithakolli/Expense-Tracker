package com.expensetracker.service;

import com.expensetracker.model.Expense;
import com.expensetracker.model.RecurringExpense;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.RecurringExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class SchedulerService {

    @Autowired
    private RecurringExpenseRepository recurringExpenseRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Scheduled(cron = "0 0 0 * * ?") // Run every day at midnight
    public void processRecurringExpenses() {
        LocalDate today = LocalDate.now();
        List<RecurringExpense> dueExpenses = recurringExpenseRepository
                .findByActiveTrueAndNextDueDateLessThanEqual(today);

        for (RecurringExpense recur : dueExpenses) {
            // Create the expense
            Expense expense = new Expense();
            expense.setAmount(recur.getAmount());
            expense.setCategory(recur.getCategory());
            expense.setDate(today);
            expense.setDescription(recur.getDescription() + " (Recurring)");
            expense.setUser(recur.getUser());

            expenseRepository.save(expense);

            // Update next due date
            LocalDate nextDate = calculateNextDueDate(recur.getNextDueDate(), recur.getFrequency());
            recur.setNextDueDate(nextDate);
            recurringExpenseRepository.save(recur);
        }
    }

    private LocalDate calculateNextDueDate(LocalDate current, RecurringExpense.Frequency frequency) {
        switch (frequency) {
            case DAILY:
                return current.plusDays(1);
            case WEEKLY:
                return current.plusWeeks(1);
            case MONTHLY:
                return current.plusMonths(1);
            case YEARLY:
                return current.plusYears(1);
            default:
                return current.plusMonths(1);
        }
    }
}
