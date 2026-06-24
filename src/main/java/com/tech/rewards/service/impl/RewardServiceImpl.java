package com.tech.rewards.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.SystemPropertyUtils;

import com.tech.rewards.dto.response.MonthlyReward;
import com.tech.rewards.dto.response.RewardResponse;
import com.tech.rewards.entity.Customer;
import com.tech.rewards.entity.Transaction;
import com.tech.rewards.exception.ResourceNotFoundException;
import com.tech.rewards.repository.CustomerRepository;
import com.tech.rewards.repository.TransactionRepository;
import com.tech.rewards.service.RewardService;
import com.tech.rewards.utils.RewardCalculator;

import lombok.extern.slf4j.Slf4j;

/**
 * Service implementation of {@link RewardService} responsible for orchestrating 
 * business logic surrounding customer reward accounts.
 * <p>
 * This class handles pulling data from data streams and grouping transaction amounts
 * chronologically by {@link YearMonth} using a {@link RewardCalculator} component.
 * </p>
 */
@Service
@Slf4j
public class RewardServiceImpl implements RewardService {
	
	private static final Logger log = LoggerFactory.getLogger(RewardServiceImpl.class);

	private final TransactionRepository transactionRepository;
	private final RewardCalculator rewardCalculator;
	private final CustomerRepository customerRepository;

	@Value("${app.history.months-lookback}")
    private int monthsLookback;
	/**
	 * Constructs the implementation with required data access objects and components.
	 *
	 * @param transactionRepository the data access layer for transaction entities
	 * @param rewardCalculator the mathematical calculation engine for rewards
	 * @param customerRepository the data access layer for customer entities
	 */
	public RewardServiceImpl(TransactionRepository transactionRepository, RewardCalculator rewardCalculator,
			CustomerRepository customerRepository) {
		this.transactionRepository = transactionRepository;
		this.rewardCalculator = rewardCalculator;
		this.customerRepository = customerRepository;
	}

	/**
	 * Computes customer milestone rewards over a rolling 3-month lookback window.
	 * Groups results safely by {@link YearMonth} to support year-boundary thresholds.
	 *
	 * @param customerId the unique database ID of the target customer
	 * @return an aggregated {@link RewardResponse} containing monthly totals
	 * @throws ResourceNotFoundException if no transaction records exist for the given customer within the time block
	 */
	@Override
	public RewardResponse getRewardsByCustomer(Long customerId) {
		
		

		log.info("--------- Inside the service method for getRewardsByCustomer by customerId for customerId {} -------------",customerId );
		
		LocalDate end = LocalDate.now();
		LocalDate start = end.minusMonths(monthsLookback);

		List<Transaction> transactions = transactionRepository.findByCustomerIdAndTransactionDateBetween(customerId,
				start, end);

		if (transactions.isEmpty()) {
			log.warn("--------- Transaction is Empty for customerId:{}  -------------",customerId );
			throw new ResourceNotFoundException("No transactions found for customer id:  " + customerId);
		}

		// Grouping dynamically using YearMonth to avoid multi-year overlapping collision errors
		Map<YearMonth, Long> monthlyRewardMap = transactions.stream()
				.collect(Collectors.groupingBy(
						transaction -> YearMonth.from(transaction.getTransactionDate()),
						Collectors.summingLong(transaction -> rewardCalculator.calculate(transaction.getAmount()))
				));
		

		//{2026-04=110,2026-05=150}
             
		//maps to DTO monthly reward
		
		List<MonthlyReward> monthlyRewards = monthlyRewardMap.entrySet().stream()
				.sorted(Map.Entry.comparingByKey()) // YearMonth naturally sorts chronologically
				.map(entry -> new MonthlyReward(
						entry.getKey().getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)+" "+entry.getKey().getYear(),
						entry.getValue()
				))
				.toList();

		long totalRewards = monthlyRewards.stream().mapToLong(MonthlyReward::getPoints).sum();

		Transaction transaction = transactions.get(0);

		log.info("--------- Successfully calculated rewards for customerId: {} ", customerId);
		
		return new RewardResponse(transaction.getCustomer().getId(), transaction.getCustomer().getName(),
				monthlyRewards, totalRewards);
	}

	/**
	 * Compiles an overview of rewards statements for all active customers in a paginated dataset.
	 *
	 * @param page the zero-based page index slice
	 * @param size the maximum size capacity boundaries of the target page
	 * @return a structured page view holding calculated customer reward summaries
	 */
	@Override
	public Page<RewardResponse> getAllRewards(int page, int size) {
		
		log.info("--------- Inside the service method for getAllRewards  -------------" );
		LocalDate end = LocalDate.now();
		LocalDate start = end.minusMonths(monthsLookback);


	    Pageable pageable = PageRequest.of(page, size);

	    Page<Customer> customersPage;

	    try {
	        customersPage = customerRepository.findAll(pageable);
	    } catch (Exception e) {
	    	log.error("Falied to fetch Customers ",e);
	        throw new RuntimeException("Failed to fetch customers",e);
	    }

	    return customersPage.map(customer -> {

	    	log.info("-- data fetching for customer {}-- ",customer.getId());
	        List<Transaction> transactions =
	                transactionRepository.findByCustomerIdAndTransactionDateBetween(customer.getId(),start,end);

	        // Grouping dynamically using YearMonth to avoid multi-year overlapping collision errors  total by mont ouput
	        Map<YearMonth, Long> monthlyRewardMap = transactions.stream()
	                .collect(Collectors.groupingBy(
	                        t -> YearMonth.from(t.getTransactionDate()),
	                        Collectors.summingLong(t -> rewardCalculator.calculate(t.getAmount()))
	                ));

	        List<MonthlyReward> monthlyRewards = monthlyRewardMap.entrySet().stream()
	                .sorted(Map.Entry.comparingByKey())
	                .map(e -> new MonthlyReward(
	                        e.getKey().getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)+" "+e.getKey().getYear(),
	                        e.getValue()
	                ))
	                .toList();

	        long total = monthlyRewards.stream()
	                .mapToLong(MonthlyReward::getPoints)
	                .sum();

	        return new RewardResponse(
	                customer.getId(),
	                customer.getName(),
	                monthlyRewards,
	                total
	        );
	    });
	}

	/**
	 * Computes customer milestone rewards inside a custom defined date range window.
	 * Groups results safely by {@link YearMonth} to preserve timeline accuracy.
	 *
	 * @param customerId the unique database ID of the target customer
	 * @param startDate the beginning boundary criteria timeline date
	 * @param endDate the final boundary criteria timeline date
	 * @return an aggregated {@link RewardResponse} matching the custom parameters
	 * @throws ResourceNotFoundException if no transaction records exist within the custom parameters
	 */
	@Override
	public RewardResponse getRewardsByCustomerAndDateRange(Long customerId, LocalDate startDate, LocalDate endDate) {
		
		log.info("--------- Inside the service method for getRewardsByCustomerAndDateRange for id: {}, startdate: {}, endDate: {} -------------",customerId,startDate,endDate );

		List<Transaction> transactions = transactionRepository.findByCustomerIdAndTransactionDateBetween(customerId,
				startDate, endDate);

		if (transactions.isEmpty()) {
			throw new ResourceNotFoundException("No transactions found for customer id: " + customerId + " in the specified date range");
		}

		// Grouping dynamically using YearMonth to avoid multi-year overlapping collision errors
		Map<YearMonth, Long> monthlyRewardMap = transactions.stream()
				.collect(Collectors.groupingBy(
						transaction -> YearMonth.from(transaction.getTransactionDate()),
						Collectors.summingLong(transaction -> rewardCalculator.calculate(transaction.getAmount()))
				));

		List<MonthlyReward> monthlyRewards = monthlyRewardMap.entrySet().stream()
				.sorted(Map.Entry.comparingByKey()) // YearMonth naturally sorts chronologically
				.map(entry -> new MonthlyReward(
						entry.getKey().getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)+" "+entry.getKey().getYear(),
						entry.getValue()
				))
				.toList();

		long totalRewards = monthlyRewards.stream().mapToLong(MonthlyReward::getPoints).sum();

		Transaction transaction = transactions.get(0);

		return new RewardResponse(transaction.getCustomer().getId(), transaction.getCustomer().getName(),
				monthlyRewards, totalRewards);
	}
}