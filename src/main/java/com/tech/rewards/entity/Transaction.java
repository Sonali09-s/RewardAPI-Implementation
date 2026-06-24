package com.tech.rewards.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Persistent JPA entity representing a retail purchase transaction.
 * <p>
 * Holds the historical data for financial ledger entries used by the 
 * computation engine to determine dynamic point allocations.
 * </p>
 */
@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    /**
     * The unique database primary key identity auto-assigned to this ledger record.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The specific {@link Customer} who completed and authorized the purchase.
     * Configured with a lazy fetch policy to minimize system memory overhead.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    /**
     * The gross financial purchase amount represented as a high-precision decimal 
     * to safely handle calculations without floating-point truncation.
     */
    @Column(name = "amount")
    private BigDecimal amount;
    
    /**
     * The exact calendar timeline date when the transaction took place.
     * Crucial for segmenting chronological point balances.
     */
    @Column(name = "transaction_date")
    private LocalDate transactionDate;
}