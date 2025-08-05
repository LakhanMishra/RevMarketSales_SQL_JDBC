package com.revmarket.model;

import java.math.BigDecimal;
public record KpiSummary(BigDecimal totalSales, BigDecimal totalGrossIncome, BigDecimal avgRating) {
    @Override public String toString(){ return "Total Sales=₹"+totalSales+", Gross Income=₹"+totalGrossIncome+", Avg Rating="+avgRating; }
}
