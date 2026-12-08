package service.report;

import model.budgetModel.Budget;
import model.categoryModel.Category;
import model.dto.DailySummaryReport;
import model.transaction.Transaction;
import org.springframework.stereotype.Service;
import service.budget.BudgetService;
import service.category.CategoryService;
import service.transaction.TransactionService;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;

@Service
public class SummaryReportService {
    private final BudgetService budgetService;
    private final CategoryService categoryService;
    private final TransactionService transactionService;

    public SummaryReportService(BudgetService BudgetService,
                                CategoryService CategoryService,
                                TransactionService TransactionService) {
        this.budgetService = BudgetService;
        this.categoryService = CategoryService;
        this.transactionService = TransactionService;
    }

    public DailySummaryReport buildReport(Integer userId, LocalDate summaryDate, Instant start, Instant end){
        List<Budget> budgets =  budgetService.getUserBudgets(userId,summaryDate);
        HashMap<String,BigDecimal[]> summaryToBudget = new HashMap<>();
        for(Budget budget: budgets){
            BigDecimal spent = BigDecimal.ZERO;
            for(Category category : categoryService.getCategoryByBudgetId(budget.getId())){
                spent = transactionService
                        .getTransactionsByCategoryId(category.getId(),summaryDate)
                        .stream()
                        .filter(tx -> tx.getType() == Transaction.TransactionType.EXPENSE)
                        .map(Transaction::getAmount)
                        .reduce(spent, BigDecimal::add);
            }
            String name = budget.getBudgetName() != null ? budget.getBudgetName() : "Budget " + budget.getId();
            summaryToBudget.put(name, new BigDecimal[]{spent, budget.getAmount().subtract(spent)});
        }

        return new DailySummaryReport(summaryDate,summaryToBudget);
    }

}
