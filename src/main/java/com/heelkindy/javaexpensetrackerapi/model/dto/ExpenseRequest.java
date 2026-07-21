package com.heelkindy.javaexpensetrackerapi.model.dto;

import com.heelkindy.javaexpensetrackerapi.model.entity.ExpenseCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseRequest {

    @NotBlank(message = "Title không được để trống")
    private String title;

    @NotNull(message = "Amount không được để trống")
    @Positive(message = "Amount phải lớn hơn 0")
    private BigDecimal amount;

    @NotNull(message = "Date không được để trống")
    private LocalDate date;

    @NotNull(message = "Category không được để trống")
    private ExpenseCategory category;

    public ExpenseRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public ExpenseCategory getCategory() {
        return category;
    }

    public void setCategory(ExpenseCategory category) {
        this.category = category;
    }
}