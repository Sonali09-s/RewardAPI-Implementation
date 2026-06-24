package com.tech.rewards.integrationtest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.tech.rewards.dto.response.RewardResponse;
import com.tech.rewards.entity.Customer;
import com.tech.rewards.entity.Transaction;
import com.tech.rewards.repository.CustomerRepository;
import com.tech.rewards.repository.TransactionRepository;
import com.tech.rewards.service.impl.RewardServiceImpl;

import jakarta.transaction.Transactional;

/**
 * 
 * Integration test suite for {@link RewardServiceImpl}. This test class
 * validates the interaction between the service layer, repository layer, and
 * underlying test database using the complete Spring application context.
 * Unlike unit tests, no dependencies are mocked, ensuring that entity mappings,
 * JPA queries, transaction management, and reward calculation logic work
 * correctly together.
 * 
 */

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class RewardServiceImplIntegrationTest {

	/** * Service under test responsible for reward calculation and aggregation. */
	@Autowired
	private RewardServiceImpl rewardService;

	/**
	 * * Repository used to persist and retrieve transaction records during tests.
	 */
	@Autowired
	private TransactionRepository transactionRepository;

	/** * Repository used to manage customer entities during test execution. */
	@Autowired
	private CustomerRepository customerRepository;

	/** * Baseline customer entity reused across test scenarios. */
	private Customer customer;

	/**
	 * * Initializes a clean database state before every test execution and seeds *
	 * standard customer and transaction records used by the integration tests. *
	 * <p>
	 * * Seeded data: *
	 * <ul>
	 * *
	 * <li>Transaction 1: ₹120 → 90 reward points</li> *
	 * <li>Transaction 2: ₹80 → 30 reward points</li> *
	 * <li>Total Expected Rewards: 120 points</li> *
	 * </ul>
	 * *
	 * </p>
	 */
	@BeforeEach
	void setup() {

		

		transactionRepository.deleteAll();
		customerRepository.deleteAll();

		customer = new Customer();
		customer.setName("John Doe");
		customer = customerRepository.save(customer);

		Transaction t1 = new Transaction();
		t1.setCustomer(customer);
		t1.setAmount(BigDecimal.valueOf(120));
		t1.setTransactionDate(LocalDate.now().minusMonths(1));

		Transaction t2 = new Transaction();
		t2.setCustomer(customer);
		t2.setAmount(BigDecimal.valueOf(80));
		t2.setTransactionDate(LocalDate.now().minusMonths(2));

		transactionRepository.saveAll(List.of(t1, t2));
	}

	/**
	 * * Verifies that rewards are successfully calculated and aggregated for a *
	 * valid customer with existing transaction history. *
	 * <p>
	 * * Validates: *
	 * <ul>
	 * *
	 * <li>Customer identification</li> *
	 * <li>Customer name mapping</li> *
	 * <li>Total reward point calculation</li> *
	 * <li>Monthly reward aggregation</li> *
	 * </ul>
	 * *
	 * </p>
	 */
	@Test
	void shouldReturnRewardsForCustomer() {

		RewardResponse response = rewardService.getRewardsByCustomer(customer.getId());

		assertNotNull(response);
		assertEquals(customer.getId(), response.getCustomerId());
		assertEquals("John Doe", response.getCustomerName());

		assertEquals(120, response.getTotalRewards());
		assertEquals(2, response.getMonthlyRewards().size());
	}

	/**
	 * * Verifies that an exception is thrown when a customer exists but has * no
	 * associated transaction records available for reward calculation.
	 */
	@Test
	void shouldThrowExceptionWhenNoTransactions() {

		transactionRepository.deleteAll();

		assertThrows(RuntimeException.class, () -> {
			rewardService.getRewardsByCustomer(customer.getId());
		});
	}

	/**
	 * * Verifies that rewards are correctly calculated when querying * transactions
	 * within a specified date range. *
	 * <p>
	 * * Ensures the service filters transactions and returns a valid * reward
	 * summary constrained to the supplied date boundaries. *
	 * </p>
	 */
	@Test
	void shouldReturnRewardsWithinDateRange() {

		LocalDate start = LocalDate.now().minusMonths(3);
		LocalDate end = LocalDate.now();

		RewardResponse response = rewardService.getRewardsByCustomerAndDateRange(customer.getId(), start, end);

		assertNotNull(response);
		assertEquals(customer.getId(), response.getCustomerId());
		assertTrue(response.getTotalRewards() > 0);
	}

	/**
	 * * Verifies that an exception is thrown when attempting to retrieve * rewards
	 * for a customer identifier that does not exist in the database.
	 */
	@Test
	void shouldThrowExceptionWhenCustomerNotFound() {

		assertThrows(RuntimeException.class, () -> rewardService.getRewardsByCustomer(999L));
	}

	/**
	 * * Verifies that an exception is raised when a valid customer is queried *
	 * using a date range that contains no matching transactions.
	 */
	@Test
	void shouldThrowExceptionWhenNoTransactionsInDateRange() {

		LocalDate start = LocalDate.now().plusDays(1);
		LocalDate end = LocalDate.now().plusDays(10);

		assertThrows(RuntimeException.class,
				() -> rewardService.getRewardsByCustomerAndDateRange(customer.getId(), start, end));
	}

	/**
	 * * Verifies that paginated reward summaries are returned correctly for * all
	 * customers in the system. *
	 * <p>
	 * * Ensures that customer records are retrieved, processed, and mapped * into a
	 * paginated reward response structure. *
	 * </p>
	 */
	@Test
	void shouldReturnAllRewards() {

		var page = rewardService.getAllRewards(0, 10);

		assertNotNull(page);
		assertFalse(page.getContent().isEmpty());

		RewardResponse response = page.getContent().get(0);

		assertEquals(customer.getId(), response.getCustomerId());
		assertEquals(120, response.getTotalRewards());
	}

	/**
	 * * Verifies that transactions occurring exactly on the supplied start or * end
	 * date boundaries are included in reward calculations. *
	 * <p>
	 * * This test validates the inclusive behavior of repository date range *
	 * queries and protects against off-by-one date filtering errors. *
	 * </p>
	 */
	@Test
	void shouldIncludeTransactionsOnBoundaryDates() {

		transactionRepository.deleteAll();

		LocalDate start = LocalDate.now().minusDays(10);
		LocalDate end = LocalDate.now();

		Transaction transaction = new Transaction();
		transaction.setCustomer(customer);
		transaction.setAmount(BigDecimal.valueOf(120));
		transaction.setTransactionDate(start);

		transactionRepository.save(transaction);

		RewardResponse response = rewardService.getRewardsByCustomerAndDateRange(customer.getId(), start, end);

		assertEquals(90, response.getTotalRewards());
	}

}
