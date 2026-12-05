package com.example.batch.repository;

import com.example.batch.model.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {

    @Modifying
    @Transactional
    @Query("update BankTransaction bt set bt.amount = bt.amount * 0.9")
    int applyTenPercentDiscountToAll();
}
