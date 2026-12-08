package service.daywise;

import model.dto.DayWiseSummary;
import model.transaction.Transaction;
import org.springframework.stereotype.Service;
import service.transaction.TransactionService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DayWiseService {

    private final TransactionService transactionService;

    public DayWiseService(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    public DayWiseSummary getByDate(String username, Date date) {
        List<Transaction> transactions = transactionService.getByDate(username, date);
        return buildSummary(date, transactions);
    }

    public List<DayWiseSummary> getByDateRange(String username, Date startDate, Date endDate) {
        List<Transaction> transactions =
                transactionService.getByDateRange(username, startDate, endDate);

        Map<Date, List<Transaction>> byDate = new LinkedHashMap<>();
        for (Transaction transaction : transactions) {
            byDate.computeIfAbsent(transaction.getTransactionDate(), key -> new ArrayList<>())
                    .add(transaction);
        }

        List<DayWiseSummary> summaries = new ArrayList<>();
        for (Map.Entry<Date, List<Transaction>> entry : byDate.entrySet()) {
            summaries.add(buildSummary(entry.getKey(), entry.getValue()));
        }
        return summaries;
    }

    private DayWiseSummary buildSummary(Date date, List<Transaction> transactions) {
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            if (transaction.getType() == Transaction.TransactionType.INCOME) {
                income = income.add(transaction.getAmount());
            } else if (transaction.getType() == Transaction.TransactionType.EXPENSE) {
                expense = expense.add(transaction.getAmount());
            }
        }

        return new DayWiseSummary(
                date,
                income,
                expense,
                income.subtract(expense),
                transactions
        );
    }
}
