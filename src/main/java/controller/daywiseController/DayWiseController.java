package controller.daywiseController;

import model.dto.DayWiseSummary;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import service.daywise.DayWiseService;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/v1/daywise")
public class DayWiseController {

    private final DayWiseService dayWiseService;

    public DayWiseController(DayWiseService dayWiseService) {
        this.dayWiseService = dayWiseService;
    }

    @GetMapping
    public ResponseEntity<DayWiseSummary> getByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date date,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(dayWiseService.getByDate(principal.getUsername(), date));
    }

    @GetMapping("/range")
    public ResponseEntity<List<DayWiseSummary>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date endDate,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(
                dayWiseService.getByDateRange(principal.getUsername(), startDate, endDate));
    }
}
