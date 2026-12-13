package com.example.FoodSprint_Back.Temp_pro;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api")
@CrossOrigin (origins="*")
@RequiredArgsConstructor
public class ExpenseController {

    private final UsersRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;

    // ================= REGISTER =================

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Users user) {

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        userRepository.save(user);

        return ResponseEntity.ok("Registration successful");
    }

    // ================= LOGIN =================

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Users request) {

        Users user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        return ResponseEntity.ok(Map.of(
                "username", user.getName(),
                "email", user.getEmail(),
                "salary",user.getSalary()
        ));
    }

    // ================= CATEGORIES =================

    @PostMapping("/categories")
    public Category createCategory(@RequestBody Category category) {
        return categoryRepository.save(category);
    }

    @GetMapping("/categories")
    public List<Category> getCategories() {
        return categoryRepository.findAll();
    }

    @GetMapping("/categories/{id}")
    public Category getCategory(@PathVariable Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {

        if (!categoryRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        categoryRepository.deleteById(id);

        return ResponseEntity.ok("Category deleted");
    }

    // ================= TRANSACTIONS =================

    @PostMapping("/transactions")
    public Transaction createTransaction(
            @RequestBody Transaction transaction,
            @RequestHeader("username") String username) {

        Users user = userRepository.findByName(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Category category = categoryRepository
                .findById(transaction.getCategory().getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        transaction.setUser(user);
        transaction.setCategory(category);

        return transactionRepository.save(transaction);
    }

    @GetMapping("/transactions")
    public List<Transaction> getTransactions(
            @RequestHeader("username") String username) {

        Users user = userRepository.findByName(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return transactionRepository.findByUser_UserId(user.getUserId());
    }

    @DeleteMapping("/transactions/{id}")
    public ResponseEntity<?> deleteTransaction(
            @PathVariable Long id,
            @RequestHeader("username") String username) {

        Users user = userRepository.findByName(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        if (!transaction.getUser().getUserId().equals(user.getUserId())) {
            return ResponseEntity.status(403).body("Access denied");
        }

        transactionRepository.delete(transaction);

        return ResponseEntity.ok("Transaction deleted successfully");
    }
}
