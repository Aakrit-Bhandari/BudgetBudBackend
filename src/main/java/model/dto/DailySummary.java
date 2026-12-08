package model.dto;

import java.time.LocalDate;

public record DailySummary(UserWrapper user, LocalDate targetDate) {
}
