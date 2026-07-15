package com.yusbarix.hatchery.repository;

import com.yusbarix.hatchery.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByDateBetweenOrderByDateAscIdAsc(LocalDate from, LocalDate to);
    List<Transaction> findAllByOrderByDateDescIdDesc();
}
