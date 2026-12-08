package model.dto;

import model.transaction.Transaction;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public record DayWiseSummary(
        Date date,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal net,
        List<Transaction> transactions
) {
}
