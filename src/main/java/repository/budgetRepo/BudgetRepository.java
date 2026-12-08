package repository.budgetRepo;

import model.budgetModel.Budget;
import model.dto.UserWrapper;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Integer> {
    List<Budget> findByUserId(Integer userId);

    Optional<Budget> findByUserIdAndMonthAndYear(Integer userId, Integer month, Integer year);

    Optional<Budget> findByIdAndUserId(Integer id, Integer userId);

    /** Distinct users that own at least one budget whose finish date is on/after {@code cutoff}. */
    @Query("""
            SELECT DISTINCT new model.dto.UserWrapper(u.username, u.email, u.id)
            FROM Budget b JOIN b.user u
            WHERE b.finishDate >= :cutoff
            ORDER BY u.id
            """)
    Slice<UserWrapper> findActiveBudgetUsers(@Param("cutoff") Date cutoff, Pageable pageable);
}
