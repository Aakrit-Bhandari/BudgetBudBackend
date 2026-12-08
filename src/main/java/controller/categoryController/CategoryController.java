package controller.categoryController;

import model.categoryModel.Category;
import model.transaction.Transaction;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import service.category.CategoryService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody Category category,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            Category saved = categoryService.create(category, principal.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Category>> getAll(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(categoryService.getAllForUser(principal.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            return ResponseEntity.ok(categoryService.getByIdForUser(id, principal.getUsername()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Integer id,
            @RequestBody Category category,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            return ResponseEntity.ok(
                    categoryService.update(id, category, principal.getUsername()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping("/{id}/transactions")
    public ResponseEntity<?> addTransactionForCategory(
            @PathVariable Integer id,
            @RequestBody Transaction transaction,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            Transaction saved = categoryService.addTransaction(
                    id, transaction, principal.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            categoryService.delete(id, principal.getUsername());
            return ResponseEntity.ok(Map.of("message", "Category deleted"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
