package repository.summaryDeliveryRepo;

import model.summaryDeliveryModel.SummaryDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface SummaryDeliveryRepository extends JpaRepository<SummaryDelivery, Integer> {

    Optional<SummaryDelivery> findByUserIdAndSummaryDate(Integer userId, LocalDate summaryDate);
}
