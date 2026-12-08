package service.transaction;

import model.categoryModel.Category;
import model.transaction.Transaction;
import model.userModel.User;
import org.springframework.stereotype.Service;
import repository.transactionRepo.TransactionRepository;
import service.category.CategoryService;
import service.userService.UserService;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserService userService;
    private final CategoryService categoryService;

    public TransactionService(
            TransactionRepository transactionRepository,
            UserService userService,
            CategoryService categoryService) {
        this.transactionRepository = transactionRepository;
        this.userService = userService;
        this.categoryService = categoryService;
    }

    public Transaction create(Transaction transaction, Integer categoryId, String userEmail) {
        // Delegates to CategoryService so category totals stay in sync
        return categoryService.addTransaction(categoryId, transaction, userEmail);
    }

    public List<Transaction> getAllForUser(String username) {
        User user = userService.findByUsername(username);
        return transactionRepository.findByUserId(user.getId());
    }

    public Transaction getByIdForUser(Integer id, String username) {
        User user = userService.findByUsername(username);
        return transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
    }

    public List<Transaction> getByDateRange(String username, Date startDate, Date endDate) {
        User user = userService.findByUsername(username);
        return transactionRepository.findByUserIdAndTransactionDateBetween(
                user.getId(), startDate, endDate);
    }

    public List<Transaction> getByDate(String username, Date date) {
        User user = userService.findByUsername(username);
        return transactionRepository.findByUserIdAndTransactionDate(user.getId(), date);
    }

    public List<Transaction> getByCategory(String username, Integer categoryId) {
        User user = userService.findByUsername(username);
        categoryService.getByIdForUser(categoryId, username);
        return transactionRepository.findByUserIdAndCategoryId(user.getId(), categoryId);
    }

    public Transaction update(Integer id, Transaction updates, Integer categoryId, String username) {
        Transaction existing = getByIdForUser(id, username);

        if (updates.getAmount() != null) {
            existing.setAmount(updates.getAmount());
        }
        if (updates.getDescription() != null) {
            existing.setDescription(updates.getDescription());
        }
        if (updates.getType() != null) {
            existing.setType(updates.getType());
        }
        if (updates.getTransactionDate() != null) {
            existing.setTransactionDate(updates.getTransactionDate());
        }
        if (categoryId != null) {
            Category category = categoryService.getByIdForUser(categoryId, username);
            existing.setCategory(category);
        }
        return transactionRepository.save(existing);
    }

    public void delete(Integer id, String username) {
        Transaction existing = getByIdForUser(id, username);
        transactionRepository.delete(existing);
    }

    public List<Transaction> getTransactionsByCategoryId(Integer categoryId, LocalDate date){
        Date day = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
        return transactionRepository.findByCategoryIdAndTransactionDate(categoryId, day);
    }
}
