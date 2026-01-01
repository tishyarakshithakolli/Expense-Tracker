package com.expensetracker.controller;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.payload.request.ExpenseRequest;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.security.UserDetailsImpl;
import com.expensetracker.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping
    public List<Expense> getMyExpenses(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {

        if (categoryId != null && startDate != null && endDate != null) {
            return expenseService.findByUserIdAndCategoryAndDateRange(userDetails.getId(), categoryId, startDate,
                    endDate);
        } else if (categoryId != null) {
            return expenseService.findByUserIdAndCategory(userDetails.getId(), categoryId);
        } else if (startDate != null && endDate != null) {
            return expenseService.findByUserIdAndDateRange(userDetails.getId(), startDate, endDate);
        }
        return expenseService.findByUserId(userDetails.getId());
    }

    @PostMapping
    public ResponseEntity<?> addExpense(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody ExpenseRequest expenseRequest) {
        User user = userRepository.findById(userDetails.getId()).orElseThrow();
        Category category = categoryRepository.findById(expenseRequest.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Expense expense = new Expense();
        expense.setAmount(expenseRequest.getAmount());
        expense.setDescription(expenseRequest.getDescription());
        expense.setDate(expenseRequest.getDate());
        expense.setCategory(category);
        expense.setUser(user);

        return ResponseEntity.ok(expenseService.save(expense));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExpense(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long id) {
        Expense expense = expenseService.findById(id).orElseThrow(() -> new RuntimeException("Expense not found"));
        if (!expense.getUser().getId().equals(userDetails.getId())) {
            return ResponseEntity.status(403).body("Unauthorized to delete this expense");
        }
        expenseService.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // For Admin to see all expenses ? Or verify users?
    // Let's stick to User seeing their own expenses first.
}
