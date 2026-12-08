package controller.budgetController;

import model.budgetModel.Budget;
import model.categoryModel.Category;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import service.budget.BudgetService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody Budget budget,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            Budget saved = budgetService.create(budget, principal.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Budget>> getAll(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(budgetService.getAllForUser(principal.getUsername()));
    }

    @GetMapping("/period")
    public ResponseEntity<?> getByPeriod(
            @RequestParam Integer month,
            @RequestParam Integer year,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            return ResponseEntity.ok(
                    budgetService.getByPeriod(principal.getUsername(), month, year));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            return ResponseEntity.ok(budgetService.getByIdForUser(id, principal.getUsername()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/{id}/spent")
    public ResponseEntity<?> getSpent(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            return ResponseEntity.ok(Map.of(
                    "budgetId", id,
                    "spent", budgetService.getSpentAmount(id, principal.getUsername()),
                    "remaining", budgetService.getRemainingAmount(id, principal.getUsername())
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Integer id,
            @RequestBody Budget budget,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            return ResponseEntity.ok(
                    budgetService.update(id, budget, principal.getUsername()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PutMapping("/{id}/addCategory")
    public ResponseEntity<?> addCategory(@PathVariable Integer id, @RequestBody Category category,
                                         @AuthenticationPrincipal UserDetails principal){
          try{
              return ResponseEntity.ok(
                      budgetService.addCategory(
                              id,category,principal.getUsername()
                      )
              );
          }catch(IllegalArgumentException e){
              return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                      .body(e.getMessage());
          }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            budgetService.delete(id, principal.getUsername());
            return ResponseEntity.ok(Map.of("message", "Budget deleted"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
