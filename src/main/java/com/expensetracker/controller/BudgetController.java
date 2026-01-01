package com.expensetracker.controller;

import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;
import com.expensetracker.model.User;
import com.expensetracker.repository.BudgetRepository;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.security.UserDetailsImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budget")
public class BudgetController {

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping
    public List<Budget> getUserBudgets(@RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        Long userId = userDetails.getId();

        if (month != null && year != null) {
            return budgetRepository.findByUserIdAndMonthAndYear(userId, month, year);
        }
        if (year != null) {
            return budgetRepository.findByUserIdAndYear(userId, year);
        }
        // Return mostly recently added or current month by default in a real app, but
        // here empty or all?
        // Let's return invalid request or handle simply.
        // For simplicity, returning empty if param is missing is safe, or implementing
        // findAllByUserId which I didn't add.
        // I'll assume current month/year if null? Or simply return based on year which
        // is usually required.
        return List.of();
    }

    @PostMapping
    public ResponseEntity<?> setBudget(@Valid @RequestBody Budget budgetRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Ensure category exists
        Category category = categoryRepository.findById(budgetRequest.getCategory().getId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        // Check if budget already exists for this month/year/category
        return budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
                user.getId(),
                category.getId(),
                budgetRequest.getMonth(),
                budgetRequest.getYear()).map(existingBudget -> {
                    existingBudget.setAmount(budgetRequest.getAmount());
                    budgetRepository.save(existingBudget);
                    return ResponseEntity.ok(existingBudget);
                }).orElseGet(() -> {
                    budgetRequest.setUser(user);
                    budgetRequest.setCategory(category); // Ensure managed entity is set
                    Budget savedBudget = budgetRepository.save(budgetRequest);
                    return ResponseEntity.ok(savedBudget);
                });
    }
}
