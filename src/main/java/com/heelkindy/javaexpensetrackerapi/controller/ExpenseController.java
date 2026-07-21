package com.heelkindy.javaexpensetrackerapi.controller;

import com.heelkindy.javaexpensetrackerapi.model.dto.ExpenseRequest;
import com.heelkindy.javaexpensetrackerapi.model.dto.ExpenseResponse;
import com.heelkindy.javaexpensetrackerapi.service.ExpensesService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpensesController {
    private final ExpensesService expensesService;

    public ExpensesController(ExpensesService expensesService) {
        this.expensesService = expensesService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse create(@Valid @RequestBody ExpenseRequest request) {
        return expensesService.create(request);
    }

    @GetMapping
    public List<ExpenseResponse> getAll() {
        return expensesService.getAll();
    }

    @GetMapping("/{id}")
    public ExpenseResponse getById(@PathVariable Long id) {
        return expensesService.getById(id);
    }
}
