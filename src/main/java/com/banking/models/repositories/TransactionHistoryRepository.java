package com.banking.models.repositories;

import com.banking.models.entities.TransactionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Repository
public interface TransactionHistoryRepository extends JpaRepository<TransactionHistory, Long> {

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM TransactionHistory t " +
           "WHERE t.sourceAccount.id = :sourceAccountId " +
           "AND t.status = :status " +
           "AND t.type = :type " +
           "AND t.createdAt BETWEEN :startOfDay AND :endOfDay")
    BigDecimal sumAmountBySourceAccountIdAndDate(
            @Param("sourceAccountId") Long sourceAccountId,
            @Param("status") TransactionHistory.TransactionStatus status,
            @Param("type") TransactionHistory.TransactionType type,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );
}
