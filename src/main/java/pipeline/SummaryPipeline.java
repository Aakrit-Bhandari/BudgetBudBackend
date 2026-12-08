package pipeline;

import lombok.extern.slf4j.Slf4j;
import model.dto.DailySummary;
import model.dto.UserWrapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import service.budget.BudgetService;
import service.rabbitMQ.SummaryRabbitConfig;

import java.time.LocalDate;
import java.time.ZoneOffset;

@Slf4j
@Component
public class SummaryPipeline {
    private static final int BATCH_SIZE = 500;
    private final BudgetService budgetService;
    private final RabbitTemplate rabbitTemplate;

    public SummaryPipeline(BudgetService budgetService, RabbitTemplate rabbitTemplate) {
        this.budgetService = budgetService;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(cron = "0 0 1 * * *", zone="UTC")
    public void enqueueDailySummaries(){
        LocalDate targetDate = LocalDate.now(ZoneOffset.UTC).minusDays(1);
        int page = 0;
        long totalQueued = 0;

        Slice<UserWrapper> users;
        do {
            users = budgetService.findActiveBudgetUserIds(PageRequest.of(page, BATCH_SIZE));

            for(UserWrapper user : users){
                rabbitTemplate.convertAndSend(
                        SummaryRabbitConfig.EXCHANGE,
                        SummaryRabbitConfig.SUMMARY_ROUTING_KEY,
                        new DailySummary(user, targetDate)
                );
                totalQueued++;
            }
            page++;
        } while(users.hasNext());

        log.info("Enqueued {} daily summary tasks for date={}", totalQueued, targetDate);
    }
}
