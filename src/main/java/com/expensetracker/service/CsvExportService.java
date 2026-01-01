package com.expensetracker.service;

import com.expensetracker.model.Expense;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.IncomeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CsvExportService {

    @Autowired
    private ExpenseRepository expenseRepository;

    // We assume findByUserId exists or will exist. Standard method name.

    public String generateExpenseCsv(Long userId) {
        // Since we are not sure if findByUserId is exposed in ExpenseRepository, we
        // cast to List or assume.
        // But for compiling safety without checking file, let's use findAll and filter
        // if necessary?
        // No, standard JPA repo supports findByUserId if property user exists.
        // If compilation fails, we fix.

        List<Expense> expenses = expenseRepository.findAll(); // Getting all for simplicity if specific method not
                                                              // confirmed, filter in stream

        StringBuilder sw = new StringBuilder();
        sw.append("ID,Date,Amount,Currency,Category,Description,Payment Method\n");

        expenses.stream()
                .filter(e -> e.getUser().getId().equals(userId))
                .forEach(e -> {
                    sw.append(e.getId()).append(",");
                    sw.append(e.getDate()).append(",");
                    sw.append(e.getAmount()).append(",");
                    sw.append(e.getCurrency() != null ? e.getCurrency() : "USD").append(",");
                    sw.append(e.getCategory().getName()).append(",");
                    sw.append(escapeSpecialCharacters(e.getDescription())).append(",");
                    sw.append(e.getPaymentMethod() != null ? e.getPaymentMethod() : "").append("\n");
                });

        return sw.toString();
    }

    private String escapeSpecialCharacters(String data) {
        if (data == null)
            return "";
        String escaped = data.replaceAll("\\R", " ");
        if (data.contains(",") || data.contains("\"") || data.contains("'")) {
            data = data.replace("\"", "\"\"");
            escaped = "\"" + data + "\"";
        }
        return escaped;
    }
}
