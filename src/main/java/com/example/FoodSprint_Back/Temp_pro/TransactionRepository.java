package com.example.FoodSprint_Back.Temp_pro;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUser_UserId(Long userId);

    List<Transaction> findByUser_UserIdAndType(Long userId, String type);

    List<Transaction> findByUser_UserIdAndCategory_CategoryId(
            Long userId, Long categoryId);
}
