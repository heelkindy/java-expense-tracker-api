package com.heelkindy.javaexpensetrackerapi.service;

import com.heelkindy.javaexpensetrackerapi.exception.ExpenseNotFoundException;
import com.heelkindy.javaexpensetrackerapi.model.dto.ExpenseRequest;
import com.heelkindy.javaexpensetrackerapi.model.dto.ExpenseResponse;
import com.heelkindy.javaexpensetrackerapi.model.dto.SummaryResponse;
import com.heelkindy.javaexpensetrackerapi.model.entity.Expense;
import com.heelkindy.javaexpensetrackerapi.model.entity.ExpenseCategory;
import com.heelkindy.javaexpensetrackerapi.model.entity.User;
import com.heelkindy.javaexpensetrackerapi.repository.ExpenseRepository;
import com.heelkindy.javaexpensetrackerapi.repository.UserRepository;
import com.heelkindy.javaexpensetrackerapi.security.SecurityUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    public ExpenseService(ExpenseRepository expenseRepository, UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        String username = SecurityUtils.getCurrentUsername();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found: " + username));
    }

    public ExpenseResponse create(ExpenseRequest request) {
        User currentUser = getCurrentUser();

        Expense expense = new Expense(
                request.getTitle(),
                request.getAmount(),
                request.getDate(),
                request.getCategory(),
                currentUser
        );

        Expense saved = expenseRepository.save(expense);
        return this.toResponse(saved);
    }

    public List<ExpenseResponse> getAll() {
        User currentUser = getCurrentUser();
        return expenseRepository.findByUser(currentUser)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ExpenseResponse getById(Long id) {
        Expense expense = findOwnedExpenseOrThrow(id);
        return this.toResponse(expense);
    }

    public List<ExpenseResponse> getFiltered(ExpenseCategory category, LocalDate startDate, LocalDate endDate) {
        User currentUser = getCurrentUser();
        List<Expense> expenses;

        if (category != null && startDate != null && endDate != null) {
            expenses = expenseRepository.findByUserAndCategoryAndDateBetween(currentUser, category, startDate, endDate);
        } else if (category != null) {
            expenses = expenseRepository.findByUserAndCategory(currentUser, category);
        } else if (startDate != null && endDate != null) {
            expenses = expenseRepository.findByUserAndDateBetween(currentUser, startDate, endDate);
        } else {
            expenses = expenseRepository.findByUser(currentUser);
        }

        return expenses.stream()
                .map(this::toResponse)
                .toList();
    }

    public SummaryResponse getSummary(String period, LocalDate customStart, LocalDate customEnd) {
        User currentUser = getCurrentUser();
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

        BigDecimal total = expenseRepository.sumAmountByUserAndDateBetween(currentUser, start, end);
        long count = expenseRepository.countByUserAndDateBetween(currentUser, start, end);

        return new SummaryResponse(label, total, count);
    }

    public ExpenseResponse update(Long id, ExpenseRequest request) {
        Expense expense = findOwnedExpenseOrThrow(id);

        expense.setTitle(request.getTitle());
        expense.setAmount(request.getAmount());
        expense.setDate(request.getDate());
        expense.setCategory(request.getCategory());

        Expense saved = expenseRepository.save(expense);
        return toResponse(saved);
    }

    public void deleted(Long id) {
        Expense expense = findOwnedExpenseOrThrow(id);
        expenseRepository.delete(expense);
    }

    private Expense findOwnedExpenseOrThrow(Long id) {
        User currentUser = getCurrentUser();
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ExpenseNotFoundException(id));

        if (!expense.getUser().getId().equals(currentUser.getId())) {
            throw new ExpenseNotFoundException(id);
        }

        return expense;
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
