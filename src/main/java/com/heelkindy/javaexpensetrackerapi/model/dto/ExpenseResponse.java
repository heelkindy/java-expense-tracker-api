package com.heelkindy.javaexpensetrackerapi.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpensesResponse {
    private Long id;
    private String title;
    private BigDecimal amount;
    private LocalDate date;
    private String category;

    public ExpensesResponse(Long id, String title, BigDecimal amount, LocalDate date, String category) {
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

    public String getCategory() {
        return category;
    }
}
