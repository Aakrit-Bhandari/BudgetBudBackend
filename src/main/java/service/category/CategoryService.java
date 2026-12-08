package service.category;

import model.categoryModel.Category;
import model.transaction.Transaction;
import model.userModel.User;
import org.springframework.stereotype.Service;
import repository.categoryRepo.CategoryRepository;
import repository.transactionRepo.TransactionRepository;
import service.userService.UserService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final UserService userService;

    public CategoryService(
            CategoryRepository categoryRepository,
            TransactionRepository transactionRepository,
            UserService userService) {
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.userService = userService;
    }

    public Category create(Category category, String username) {
        User user = userService.findByUsername(username);
        if (categoryRepository.existsByNameAndUserId(category.getName(), user.getId())) {
            throw new IllegalArgumentException("Category already exists");
        }
        category.setUser(user);
        category.setCreatedAt(new Date());
        if (category.getTotalAmountUsed() == null) {
            category.setTotalAmountUsed(BigDecimal.ZERO);
        }
        return categoryRepository.save(category);
    }

    public List<Category> getAllForUser(String username) {
        User user = userService.findByUsername(username);
        return categoryRepository.findByUserId(user.getId());
    }

    public Category getByIdForUser(Integer id, String username) {
        User user = userService.findByUsername(username);
        return categoryRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
    }

    public Category update(Integer id, Category updates, String username) {
        Category existing = getByIdForUser(id, username);
        if (updates.getName() != null) {
            existing.setName(updates.getName());
        }
        if (updates.getTotalAllocatedAmount() != null) {
            existing.setTotalAllocatedAmount(updates.getTotalAllocatedAmount());
        }
        return categoryRepository.save(existing);
    }

    public Transaction addTransaction(Integer id, Transaction transaction, String userEmail) {
        User user = userService.findByUsername(userEmail);
        Category category = getByIdForUser(id, userEmail);

        if (transaction.getAmount() == null) {
            throw new IllegalArgumentException("Transaction amount is required");
        }
        if (transaction.getType() == null) {
            throw new IllegalArgumentException("Transaction type is required");
        }

        transaction.setUser(user);
        transaction.setCategory(category);
        if (transaction.getTransactionDate() == null) {
            transaction.setTransactionDate(new Date());
        }
        transaction.setCreatedAt(new Date());

        Transaction saved = transactionRepository.save(transaction);
        category.getTransactions().add(saved);

//        if (saved.getType() == Transaction.TransactionType.EXPENSE) {
            BigDecimal used = category.getTotalAmountUsed() != null
                    ? category.getTotalAmountUsed()
                    : BigDecimal.ZERO;
            category.setTotalAmountUsed(used.add(saved.getAmount()));
            categoryRepository.save(category);
//        }

        return saved;
    }

    public void delete(Integer id, String username) {
        Category existing = getByIdForUser(id, username);
        categoryRepository.delete(existing);
    }

    public List<Category> getCategoryByBudgetId(Integer budgetId){
        return categoryRepository.findCategoryByBudgetId(budgetId);
    }
}
