package controller.transactionController;

import model.transaction.Transaction;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import service.transaction.TransactionService;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody Transaction transaction,
            @RequestParam Integer categoryId,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            Transaction saved = transactionService.create(
                    transaction, categoryId, principal.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Transaction>> getAll(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(transactionService.getAllForUser(principal.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            return ResponseEntity.ok(transactionService.getByIdForUser(id, principal.getUsername()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/range")
    public ResponseEntity<List<Transaction>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date endDate,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(
                transactionService.getByDateRange(principal.getUsername(), startDate, endDate));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<?> getByCategory(
            @PathVariable Integer categoryId,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            return ResponseEntity.ok(
                    transactionService.getByCategory(principal.getUsername(), categoryId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Integer id,
            @RequestBody Transaction transaction,
            @RequestParam(required = false) Integer categoryId,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            return ResponseEntity.ok(
                    transactionService.update(id, transaction, categoryId, principal.getUsername()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            transactionService.delete(id, principal.getUsername());
            return ResponseEntity.ok(Map.of("message", "Transaction deleted"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
