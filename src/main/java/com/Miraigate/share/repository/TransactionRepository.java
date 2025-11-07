package com.Miraigate.share.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Miraigate.share.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
}
