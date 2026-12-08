package service.budget;

import model.budgetModel.Budget;
import model.categoryModel.Category;
import model.dto.UserWrapper;
import model.transaction.Transaction;
import model.userModel.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import repository.budgetRepo.BudgetRepository;
import repository.categoryRepo.CategoryRepository;
import repository.transactionRepo.TransactionRepository;
import service.category.CategoryService;
import service.userService.UserService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final UserService userService;
    private final CategoryService categoryService;

    public BudgetService(
            BudgetRepository budgetRepository,
            TransactionRepository transactionRepository,
            CategoryService categoryService,
            UserService userService) {
        this.budgetRepository = budgetRepository;
        this.categoryService = categoryService;
        this.transactionRepository = transactionRepository;
        this.userService = userService;
    }

    public Budget create(Budget budget, String username) {
        if (budget.getAmount() == null || budget.getMonth() == null || budget.getYear() == null) {
            throw new IllegalArgumentException("Budget amount, month and year are required");
        }
        if (budget.getMonth() < 1 || budget.getMonth() > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        User user = userService.findByUsername(username);

        budgetRepository.findByUserIdAndMonthAndYear(user.getId(), budget.getMonth(), budget.getYear())
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Budget already exists for this period");
                });

        budget.setUser(user);
        budget.setCreatedAt(new Date());
        if (budget.getFinishDate() == null) {
            budget.setFinishDate(monthRange(budget.getMonth(), budget.getYear())[1]);
        }
        return budgetRepository.save(budget);
    }

    public List<Budget> getAllForUser(String username) {
        User user = userService.findByUsername(username);
        return budgetRepository.findByUserId(user.getId());
    }

    public Budget getByPeriod(String username, Integer month, Integer year) {
        User user = userService.findByUsername(username);
        return budgetRepository.findByUserIdAndMonthAndYear(user.getId(), month, year)
                .orElseThrow(() -> new IllegalArgumentException("Budget not found for this period"));
    }

    public Budget getByIdForUser(Integer id, String username) {
        User user = userService.findByUsername(username);
        return budgetRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Budget not found"));
    }

    public Budget update(Integer id, Budget updates, String username) {
        Budget existing = getByIdForUser(id, username);

        if (updates.getAmount() != null) {
            existing.setAmount(updates.getAmount());
        }
        if (updates.getMonth() != null) {
            existing.setMonth(updates.getMonth());
        }
        if (updates.getYear() != null) {
            existing.setYear(updates.getYear());
        }

        budgetRepository.findByUserIdAndMonthAndYear(
                        existing.getUser().getId(), existing.getMonth(), existing.getYear())
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> {
                    throw new IllegalArgumentException("Budget already exists for this period");
                });

        return budgetRepository.save(existing);
    }

    public void delete(Integer id, String username) {
        Budget existing = getByIdForUser(id, username);
        budgetRepository.delete(existing);
    }

    /** Sum of all expense transactions in the budget period (all categories). */
    public BigDecimal getSpentAmount(Integer budgetId, String username) {
        Budget budget = getByIdForUser(budgetId, username);
        Date[] range = monthRange(budget.getMonth(), budget.getYear());

        return transactionRepository
                .findByUserIdAndTransactionDateBetween(budget.getUser().getId(), range[0], range[1])
                .stream()
                .filter(tx -> tx.getType() == Transaction.TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getRemainingAmount(Integer budgetId, String username) {
        Budget budget = getByIdForUser(budgetId, username);
        return budget.getAmount().subtract(getSpentAmount(budgetId, username));
    }

    private Date[] monthRange(Integer month, Integer year) {
        Calendar start = Calendar.getInstance();
        start.clear();
        start.set(year, month - 1, 1);

        Calendar end = Calendar.getInstance();
        end.clear();
        end.set(year, month - 1, start.getActualMaximum(Calendar.DAY_OF_MONTH));

        return new Date[]{start.getTime(), end.getTime()};
    }

    public Category addCategory(Integer budgetId, Category category,String userName) {
        Category newCategory = this.categoryService.create(category,userName);
        Budget budget = getByIdForUser(budgetId, userName);

        if(budget.getCategories()==null){
            budget.setCategories(new ArrayList<>());
        }
        budget.getCategories().add(newCategory);
        budgetRepository.save(budget);
        return newCategory;
    }

    public Slice<UserWrapper> findActiveBudgetUserIds(Pageable pageable) {
        // include budgets that finished within the last day so yesterday's summary is still sent
        Date cutoff = new Date(System.currentTimeMillis() - 24L * 60 * 60 * 1000);
        return budgetRepository.findActiveBudgetUsers(cutoff, pageable);
    }

    public List<Budget> getUserBudgets(Integer userId, LocalDate summaryDate) {
        return budgetRepository
                .findByUserIdAndMonthAndYear(userId, summaryDate.getMonthValue(), summaryDate.getYear())
                .map(List::of)
                .orElseGet(List::of);
    }
}
