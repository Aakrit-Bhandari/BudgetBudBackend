package repository.transactionRepo;

import model.transaction.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Integer> {

    List<Transaction> findByUserId(Integer userId);

    List<Transaction> findByUserIdAndTransactionDate(Integer userId, Date transactionDate);

    List<Transaction> findByUserIdAndTransactionDateBetween(
            Integer userId, Date startDate, Date endDate);

    Optional<Transaction> findByIdAndUserId(Integer id, Integer userId);

    List<Transaction> findByUserIdAndCategoryId(Integer userId, Integer categoryId);

    List<Transaction> findByCategoryIdAndTransactionDate(Integer categoryId, Date transactionDate);
}
