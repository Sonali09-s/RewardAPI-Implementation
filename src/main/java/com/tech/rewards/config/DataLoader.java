package com.tech.rewards.config;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.tech.rewards.entity.Customer;
import com.tech.rewards.entity.Transaction;
import com.tech.rewards.repository.CustomerRepository;
import com.tech.rewards.repository.TransactionRepository;

import jakarta.annotation.PostConstruct;

@Component
public class DataLoader {
	  private final CustomerRepository customerRepository;
	    private final TransactionRepository transactionRepository;

	    public DataLoader(CustomerRepository customerRepository,
	                      TransactionRepository transactionRepository) {
	        this.customerRepository = customerRepository;
	        this.transactionRepository = transactionRepository;
	    }

	    @PostConstruct
	    public void loadData() {
	    	 Customer c1 = customerRepository.save(new Customer(null, "John"));
	         Customer c2 = customerRepository.save(new Customer(null, "Alice"));
	         Customer c3 = customerRepository.save(new Customer(null, "Bob"));
	         Customer c4 = customerRepository.save(new Customer(null, "Divya"));

	         // 📅 Helper dates (last 3 months window)
	         LocalDate d1 = LocalDate.now().minusDays(5);
	         LocalDate d2 = LocalDate.now().minusDays(10);
	         LocalDate d3 = LocalDate.now().minusDays(15);
	         LocalDate d4 = LocalDate.now().minusDays(20);
	         LocalDate d5 = LocalDate.now().minusDays(25);
	         LocalDate d6 = LocalDate.now().minusDays(30);
	         LocalDate d7 = LocalDate.now().minusDays(40);
	         LocalDate d8 = LocalDate.now().minusDays(50);
	         LocalDate d9 = LocalDate.now().minusDays(60);
	         LocalDate d10 = LocalDate.now().minusDays(70);

	         // 💳 Transactions (20 total)

	         transactionRepository.save(new Transaction(null, c1, new BigDecimal("120"), d1)); // >100
	         transactionRepository.save(new Transaction(null, c1, new BigDecimal("80"), d2));
	         transactionRepository.save(new Transaction(null, c1, new BigDecimal("50"), d3)); // boundary
	         transactionRepository.save(new Transaction(null, c1, new BigDecimal("200"), d4)); // high

	         transactionRepository.save(new Transaction(null, c1, new BigDecimal("30"), d7)); // no reward

	         transactionRepository.save(new Transaction(null, c2, new BigDecimal("150"), d1));
	         transactionRepository.save(new Transaction(null, c2, new BigDecimal("60"), d2));
	         transactionRepository.save(new Transaction(null, c2, new BigDecimal("110"), d5));
	         transactionRepository.save(new Transaction(null, c2, new BigDecimal("45"), d6)); // no reward
	         transactionRepository.save(new Transaction(null, c2, new BigDecimal("95"), d8));

	         transactionRepository.save(new Transaction(null, c3, new BigDecimal("300"), d1));
	         transactionRepository.save(new Transaction(null, c3, new BigDecimal("70"), d2));
	         transactionRepository.save(new Transaction(null, c3, new BigDecimal("100"), d3)); // boundary
	         transactionRepository.save(new Transaction(null, c3, new BigDecimal("55"), d4));
	         transactionRepository.save(new Transaction(null, c3, new BigDecimal("40"), d5));

	         transactionRepository.save(new Transaction(null, c3, new BigDecimal("130"), d6));
	         transactionRepository.save(new Transaction(null, c3, new BigDecimal("85"), d7));
	         transactionRepository.save(new Transaction(null, c3, new BigDecimal("175"), d8));
	         transactionRepository.save(new Transaction(null, c3, new BigDecimal("65"), d9));
	         transactionRepository.save(new Transaction(null, c3, new BigDecimal("110"), d10));
	    }
}
