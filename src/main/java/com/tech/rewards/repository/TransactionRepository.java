package com.tech.rewards.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tech.rewards.entity.Transaction;

import java.time.LocalDate;
import java.util.List;

/**
 * Data access layer repository interface for managing historical {@link Transaction} records.
 * <p>
 * Provides customized abstractions to perform optimized lookup queries against indexed 
 * database columns like customer IDs and chronological timeline values.
 * </p>
 */
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

	/**
     * Finds all purchase ledger transactions linked to a particular customer identifier.
     *
     * @param customerId the unique database target account primary key
     * @return a unmodifiable {@link List} containing all matched customer transactions
     */
	List<Transaction> findByCustomerIdAndTransactionDateBetween(
            Long customerId,
            LocalDate startDate,
            LocalDate endDate
    );

	/**
     * Queries and filters transaction ledger listings for a target customer constrained 
     * within strict historical timeline boundary intervals.
     *
     * @param customerId the unique database target account primary key
     * @param startDate the beginning search criteria boundary threshold
     * @param endDate the final cutoff search criteria boundary threshold
     * @return a filtered {@link List} of transactions matching the explicit time block window
     */
    List<Transaction> findByCustomerId(Long customerId);
}
