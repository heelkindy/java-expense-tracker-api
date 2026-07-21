package com.heelkindy.javaexpensetrackerapi.repository;

import com.heelkindy.javaexpensetrackerapi.model.entity.Expense;
import com.heelkindy.javaexpensetrackerapi.model.entity.ExpenseCategory;
import com.heelkindy.javaexpensetrackerapi.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByUser(User user);

    List<Expense> findByUserAndCategory(User user, ExpenseCategory category);

    List<Expense> findByUserAndDateBetween(User user, LocalDate date, LocalDate date2);

    List<Expense> findByUserAndCategoryAndDateBetween(User user, ExpenseCategory category, LocalDate date, LocalDate date2);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user = :user AND e.date BETWEEN :start AND :end")
    BigDecimal sumAmountByUserAndDateBetween(@Param("user") User user, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT COUNT(e) FROM Expense e WHERE e.user = :user AND e.date BETWEEN :start AND :end")
    long countByUserAndDateBetween(@Param("user") User user, @Param("start") LocalDate start, @Param("end") LocalDate end);

}
