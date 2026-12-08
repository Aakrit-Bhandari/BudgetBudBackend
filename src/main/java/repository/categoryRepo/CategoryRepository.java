package repository.categoryRepo;

import model.categoryModel.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    List<Category> findByUserId(Integer userId);

    Optional<Category> findByIdAndUserId(Integer id, Integer userId);

    boolean existsByNameAndUserId(String name, Integer userId);

    @Query("SELECT c FROM Budget b JOIN b.categories c WHERE b.id = :budgetId")
    List<Category> findCategoryByBudgetId(@Param("budgetId") Integer budgetId);
}
