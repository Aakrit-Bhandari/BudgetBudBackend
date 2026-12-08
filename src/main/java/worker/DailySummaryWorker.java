package worker;

import enums.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import model.dto.DailySummary;
import model.dto.DailySummaryReport;
import model.dto.UserWrapper;
import model.summaryDeliveryModel.SummaryDelivery;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import repository.summaryDeliveryRepo.SummaryDeliveryRepository;
import service.email.SummaryEmailService;
import service.rabbitMQ.SummaryRabbitConfig;
import service.report.SummaryReportService;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailySummaryWorker {

    private final SummaryDeliveryRepository deliveryRepository;
    private final SummaryReportService reportService;
    private final SummaryEmailService emailService;

    // Intentionally not @Transactional: every save() below commits on its own, so the
    // FAILED status / lastError survive when the exception is rethrown (message -> DLQ).
    @RabbitListener(
            queues = SummaryRabbitConfig.SUMMARY_QUEUE,
            concurrency = "3-10"
    )
    public void handleTask(DailySummary summary){
        UserWrapper user = summary.user();
        Integer userId = user.userId();
        String userEmail = user.email();
        LocalDate summaryDate = summary.targetDate();

        SummaryDelivery delivery = findOrCreate(userId, summaryDate);

        if(Status.DELIVERED.equals(delivery.getStatus())){
            log.debug("Skipping already sent summary from userId={} date={}",userId,summaryDate);
            return;
        }

        delivery.incrementAttempts();
        delivery = deliveryRepository.save(delivery);

        try{
            Instant start = summaryDate.atStartOfDay().toInstant(ZoneOffset.UTC);
            Instant end = summaryDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);

            DailySummaryReport report = reportService.buildReport(userId,summaryDate,start,end);
            emailService.sendDailySummary(userEmail,report);

            delivery.markSent(Instant.now());
            deliveryRepository.save(delivery);
        }catch(RuntimeException e){
            delivery.markFailed(e.getMessage());
            deliveryRepository.save(delivery);
            log.error("Failed daily summary for userId={} and date={}",userId,summaryDate,e);
            throw e;
        }
    }

    private SummaryDelivery findOrCreate(Integer userId, LocalDate summaryDate){
        return deliveryRepository.findByUserIdAndSummaryDate(userId, summaryDate)
                .orElseGet(() -> {
                    try{
                        return deliveryRepository.saveAndFlush(SummaryDelivery.pending(userId, summaryDate));
                    }catch(DataIntegrityViolationException e){
                        // another worker inserted the row first (unique user_id + summary_date)
                        return deliveryRepository.findByUserIdAndSummaryDate(userId, summaryDate)
                                .orElseThrow(() -> e);
                    }
                });
    }
}
