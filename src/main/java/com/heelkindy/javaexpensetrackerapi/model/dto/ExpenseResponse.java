package com.heelkindy.javaexpensetrackerapi.model.dto;

import com.heelkindy.javaexpensetrackerapi.model.entity.ExpenseCategory;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseResponse {
    private Long id;
    private String title;
    private BigDecimal amount;
    private LocalDate date;
    private ExpenseCategory category;

    public ExpenseResponse(Long id, String title, BigDecimal amount, LocalDate date, ExpenseCategory category) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.date = date;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public ExpenseCategory getCategory() {
        return category;
    }
}
