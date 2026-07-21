package com.heelkindy.javaexpensetrackerapi.service;

import com.heelkindy.javaexpensetrackerapi.model.dto.ExpenseRequest;
import com.heelkindy.javaexpensetrackerapi.model.dto.ExpensesResponse;
import com.heelkindy.javaexpensetrackerapi.model.entity.Expense;
import com.heelkindy.javaexpensetrackerapi.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExpensesService {
    private final ExpenseRepository expenseRepository;

    public ExpensesService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public ExpensesResponse create(ExpenseRequest request) {
        Expense expense = new Expense(
                request.getTitle(),
                request.getAmount(),
                request.getDate(),
                request.getCategory()
        );

        Expense saved = expenseRepository.save(expense);
        return this.toResponse(saved);
    }

    public List<ExpensesResponse> getAll() {
        return expenseRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ExpenseResponse getById(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found with id: " + id));
        return this.toResponse(expense);
    }

    public ExpensesResponse update(Long id, ExpenseRequest request) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found with id: " + id));

        expense.setTitle(request.getTitle());
        expense.setAmount(request.getAmount());
        expense.setDate(request.getDate());
        expense.setCategory(request.getCategory());

        Expense saved = expenseRepository.save(expense);
        return toResponse(saved);
    }

    public void deleted(Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new RuntimeException("Expenses not found with id: " + id);
        }
        expenseRepository.deleteById(id);
    }

    private ExpensesResponse toResponse(Expense expense) {
        return new ExpensesResponse(
                expense.getId(),
                expense.getTitle(),
                expense.getAmount(),
                expense.getDate(),
                expense.getCategory()
        );
    }
}
