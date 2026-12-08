package model.summaryDeliveryModel;

import enums.Status;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "summaryDelivery",
        uniqueConstraints = {
            @UniqueConstraint(name = "uq_summary_user_date",columnNames = {"user_id","summary_date"})
        }
)
@Getter
@Setter
@NoArgsConstructor
public class SummaryDelivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private Status status;

    @Column(name="user_id",nullable = false)
    private Integer userId;
    @Column(name="summary_date",nullable = false)
    private LocalDate summaryDate;
    @Column(nullable = false)
    private Integer attempts;

    @Column(name="last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name="sent_at")
    private Instant sentAt;

    public static SummaryDelivery pending(Integer userId, LocalDate summaryDate){
        SummaryDelivery delivery = new SummaryDelivery();
        delivery.setUserId(userId);
        delivery.setSummaryDate(summaryDate);
        delivery.setStatus(Status.PENDING);
        delivery.setAttempts(0);
        return delivery;
    }

    public void incrementAttempts(){
        this.attempts = (this.attempts==null?0:this.attempts)+1;
    }

    public void markSent(Instant sentTime){
        this.status = Status.DELIVERED;
        this.sentAt = sentTime;
        this.lastError = null;
    }

    public void markFailed(String errorMessage){
        this.status = Status.FAILED;
        this.lastError = errorMessage !=null && errorMessage.length() > 1000 ?
                errorMessage.substring(0,1000):errorMessage;
    }

}
