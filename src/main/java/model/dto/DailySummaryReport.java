package model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;

//public record DailySummaryReport(LocalDate summaryDate, BigDecimal totalSpent, BigDecimal remainingBudget) {
//}

public record DailySummaryReport(LocalDate summaryDate,HashMap<String,BigDecimal[]> budgetSummary){
}