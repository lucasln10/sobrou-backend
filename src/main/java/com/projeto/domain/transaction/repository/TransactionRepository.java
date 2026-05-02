package com.projeto.domain.transaction.repository;

import com.projeto.domain.transaction.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByUserId(Long userId, Pageable pageable);

    Page<Transaction> findByUserIdAndDateBetween(
            Long userId,
            LocalDate start,
            LocalDate end,
            Pageable pageable
    );

    Page<Transaction> findByUserIdAndDateGreaterThanEqual(
            Long userId,
            LocalDate start,
            Pageable pageable
    );

    Page<Transaction> findByUserIdAndDateLessThanEqual(
            Long userId,
            LocalDate end,
            Pageable pageable
    );

    void deleteByExtractIdAndUserId(Long extractId, Long userId);

    boolean existsByExtractIdAndUserId(Long extractId, Long userId);

}
