package com.tech.rewards.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.tech.rewards.dto.response.RewardResponse;
import com.tech.rewards.entity.Customer;
import com.tech.rewards.entity.Transaction;
import com.tech.rewards.exception.ResourceNotFoundException;
import com.tech.rewards.repository.CustomerRepository;
import com.tech.rewards.repository.TransactionRepository;
import com.tech.rewards.service.impl.RewardServiceImpl;
import com.tech.rewards.utils.RewardCalculator;

/**
 * Unit test suite for {@link RewardServiceImpl} leveraging Mockito for
 * dependency isolation.
 * <p>
 * This class tests the core business logic of orchestrating reward points
 * across multiple data components without invoking database persistence
 * networks or full Spring contexts.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
class RewardServiceImplTest {

	/**
	 * Mocked data access layer for retrieving customer transaction records.
	 */
	@Mock
	private TransactionRepository transactionRepository;

	/**
	 * Mocked data access layer for retrieving system customer profiles.
	 */
	@Mock
	private CustomerRepository customerRepository;
	
	/**
	 * Mocked mathematical reward point calculator.
	 */
	@Mock
	private RewardCalculator rewardCalculator;

	/**
     * Service instance under test with mocked dependencies automatically injected.
     */
	@InjectMocks
	private RewardServiceImpl rewardService;

	/**
     * Verifies that a valid customer ID successfully accumulates points across multiple 
     * transaction entries and aggregates them into a correct monthly breakdown response DTO.
     */
	@Test
	void shouldReturnRewardsForCustomer() {

		Customer customer = new Customer();
		customer.setId(1L);
		customer.setName("John");

		Transaction t1 = new Transaction(1L, customer, BigDecimal.valueOf(120), LocalDate.now().minusDays(5));

		Transaction t2 = new Transaction(2L, customer, BigDecimal.valueOf(70), LocalDate.now().minusDays(10));

		List<Transaction> transactions = List.of(t1, t2);

		when(transactionRepository.findByCustomerIdAndTransactionDateBetween(anyLong(), any(LocalDate.class),
				any(LocalDate.class))).thenReturn(transactions);

		when(rewardCalculator.calculate(BigDecimal.valueOf(120))).thenReturn(90);

		when(rewardCalculator.calculate(BigDecimal.valueOf(70))).thenReturn(20);

		RewardResponse response = rewardService.getRewardsByCustomer(1L);

		assertNotNull(response);
		assertEquals(1L, response.getCustomerId());
		assertEquals("John", response.getCustomerName());
		assertEquals(110L, response.getTotalRewards());
		assertEquals(1, response.getMonthlyRewards().size());
	}

	/**
     * Verifies that a {@link ResourceNotFoundException} is thrown when trying to fetch 
     * a summary for a customer profile that contains zero historic transaction entries.
     */
	@Test
	void shouldThrowExceptionWhenNoTransactionsFound() {

		when(transactionRepository.findByCustomerIdAndTransactionDateBetween(anyLong(), any(LocalDate.class),
				any(LocalDate.class))).thenReturn(Collections.emptyList());

		assertThrows(ResourceNotFoundException.class, () -> rewardService.getRewardsByCustomer(1L));
	}

	/**
     * Verifies that the service accurately filters data records and evaluates points 
     * when provided a customized constraint window date range query boundary.
     */
	@Test
	void shouldReturnRewardsForCustomDateRange() {

		Customer customer = new Customer();
		customer.setId(1L);
		customer.setName("John");

		Transaction transaction = new Transaction(1L, customer, BigDecimal.valueOf(120), LocalDate.now());

		when(transactionRepository.findByCustomerIdAndTransactionDateBetween(eq(1L), any(LocalDate.class),
				any(LocalDate.class))).thenReturn(List.of(transaction));

		when(rewardCalculator.calculate(BigDecimal.valueOf(120))).thenReturn(90);

		RewardResponse response = rewardService.getRewardsByCustomerAndDateRange(1L, LocalDate.now().minusMonths(1),
				LocalDate.now());

		assertEquals(90L, response.getTotalRewards());
	}

	/**
     * Verifies that a {@link ResourceNotFoundException} is generated if a custom date 
     * search window yields an empty transaction result dataset for the specified customer.
     */
	@Test
	void shouldThrowExceptionForCustomDateRangeWhenNoTransactionsFound() {

		when(transactionRepository.findByCustomerIdAndTransactionDateBetween(anyLong(), any(LocalDate.class),
				any(LocalDate.class))).thenReturn(Collections.emptyList());

		assertThrows(ResourceNotFoundException.class, () -> rewardService.getRewardsByCustomerAndDateRange(1L,
				LocalDate.now().minusMonths(1), LocalDate.now()));
	}

	/**
     * Verifies that bulk processing pagination filters system records accurately and matches 
     * structured client page response container models.
     */
	@Test
	void shouldReturnAllRewards() {

		Customer customer = new Customer();
		customer.setId(1L);
		customer.setName("John");

		Page<Customer> customerPage = new PageImpl<>(List.of(customer), PageRequest.of(0, 10), 1);

		when(customerRepository.findAll(any(Pageable.class))).thenReturn(customerPage);

		Transaction transaction = new Transaction(1L, customer, BigDecimal.valueOf(120), LocalDate.now());

		when(transactionRepository.findByCustomerIdAndTransactionDateBetween(eq(1L), any(LocalDate.class),
				any(LocalDate.class))).thenReturn(List.of(transaction));

		when(rewardCalculator.calculate(BigDecimal.valueOf(120))).thenReturn(90);

		Page<RewardResponse> result = rewardService.getAllRewards(0, 10);

		assertEquals(1, result.getContent().size());
		assertEquals(90L, result.getContent().get(0).getTotalRewards());
	}

	/**
     * Verifies that underlying core network or storage subsystem data failures are caught, 
     * handled gracefully, and wrapped into standard contextual domain runtime errors.
     */
	@Test
	void shouldThrowExceptionWhenRepositoryFails() {

		when(customerRepository.findAll(any(Pageable.class))).thenThrow(new RuntimeException("Database Error"));

		RuntimeException exception = assertThrows(RuntimeException.class, () -> rewardService.getAllRewards(0, 10));

		assertEquals("Failed to fetch customers", exception.getMessage());
	}

}
