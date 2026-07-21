package com.heelkindy.javaexpensetrackerapi.service;

import com.heelkindy.javaexpensetrackerapi.exception.ExpenseNotFoundException;
import com.heelkindy.javaexpensetrackerapi.model.dto.ExpenseRequest;
import com.heelkindy.javaexpensetrackerapi.model.dto.ExpenseResponse;
import com.heelkindy.javaexpensetrackerapi.model.dto.SummaryResponse;
import com.heelkindy.javaexpensetrackerapi.model.entity.Expense;
import com.heelkindy.javaexpensetrackerapi.model.entity.ExpenseCategory;
import com.heelkindy.javaexpensetrackerapi.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public ExpenseResponse create(ExpenseRequest request) {
        Expense expense = new Expense(
                request.getTitle(),
                request.getAmount(),
                request.getDate(),
                request.getCategory()
        );

        Expense saved = expenseRepository.save(expense);
        return this.toResponse(saved);
    }

    public List<ExpenseResponse> getAll() {
        return expenseRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ExpenseResponse getById(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ExpenseNotFoundException(id));
        return this.toResponse(expense);
    }

    public List<ExpenseResponse> getFiltered(ExpenseCategory category, LocalDate startDate, LocalDate endDate) {
        List<Expense> expenses;

        if (category != null && startDate != null && endDate != null) {
            expenses = expenseRepository.findByCategoryAndDateBetween(category, startDate, endDate);
        } else if (category != null) {
            expenses = expenseRepository.findByCategory(category);
        } else if (startDate != null && endDate != null) {
            expenses = expenseRepository.findByDateBetween(startDate, endDate);
        } else {
            expenses = expenseRepository.findAll();
        }

        return expenses.stream()
                .map(this::toResponse)
                .toList();
    }

    public SummaryResponse getSummary(String period, LocalDate customStart, LocalDate customEnd) {
        LocalDate start;
        LocalDate end = LocalDate.now();
        String label;

        if (customStart != null && customEnd != null) {
            start = customStart;
            end = customEnd;
            label = "custom";
        } else {
            switch (period != null ? period : "month") {
                case "week" -> {
                    start = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                    label = "week";
                }

                case "3months" -> {
                    start = LocalDate.now().minusMonths(3);
                    label = "3months";
                }

                case "year" -> {
                    start = LocalDate.now().with(TemporalAdjusters.firstDayOfYear());
                    label = "year";
                }
                default -> {
                    start = LocalDate.now().with(TemporalAdjusters.firstDayOfMonth());
                    label = "month";
                }
            }
        }

        BigDecimal total = expenseRepository.sumAmountByDateBetween(start, end);
        long count = expenseRepository.countByDateBetween(start, end);

        return new SummaryResponse(label, total, count);
    }

    public ExpenseResponse update(Long id, ExpenseRequest request) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ExpenseNotFoundException(id));

        expense.setTitle(request.getTitle());
        expense.setAmount(request.getAmount());
        expense.setDate(request.getDate());
        expense.setCategory(request.getCategory());

        Expense saved = expenseRepository.save(expense);
        return toResponse(saved);
    }

    public void deleted(Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new ExpenseNotFoundException(id);
        }
        expenseRepository.deleteById(id);
    }

    private ExpenseResponse toResponse(Expense expense) {
        return new ExpenseResponse(
                expense.getId(),
                expense.getTitle(),
                expense.getAmount(),
                expense.getDate(),
                expense.getCategory()
        );
    }
}
