package com.heelkindy.javaexpensetrackerapi.model.dto;

import java.math.BigDecimal;

public class SummaryResponse {
    private String period;
    private BigDecimal totalAmount;
    private long count;

    public SummaryResponse(String period, BigDecimal totalAmount, long count) {
        this.period = period;
        this.totalAmount = totalAmount;
        this.count = count;
    }

    public String getPeriod() {
        return period;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public long getCount() {
        return count;
    }
}
