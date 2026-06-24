package com.tech.rewards.service;


import java.time.LocalDate;

import org.springframework.data.domain.Page;

import com.tech.rewards.dto.response.RewardResponse;

/**
 * Service interface defining operations for managing and computing customer loyalty 
 * reward points based on historical transaction records.
 */
public interface RewardService {
	
	/**
     * Computes the aggregated total and month-by-month reward points breakdown 
     * for a specific customer within the designated tracking window.
     *
     * @param customerId the unique database ID of the target customer
     * @return a {@link RewardResponse} DTO containing the complete point profile for the customer
     */
	public RewardResponse getRewardsByCustomer(Long customerId);
	
	
	/**
     * Retrieves a paginated list of reward summaries and monthly point breakdowns 
     * for all customers registered in the system.
     *
     * @param page the zero-based page index to retrieve
     * @param size the maximum number of customer profiles to return per page slice
     * @return a {@link Page} container holding the calculated {@link RewardResponse} records
     */
	public Page<RewardResponse> getAllRewards(int page, int size);
	
	
	/**
	 * Computes custom timeline reward metrics for a specific customer inside explicit date boundaries.
	 *
	 * @param customerId the database ID of the target customer
	 * @param startDate the start boundary criteria threshold
	 * @param endDate the end boundary criteria threshold
	 * @return an aggregated points metrics profile wrapper DTO
	 */
	RewardResponse getRewardsByCustomerAndDateRange(Long customerId, LocalDate startDate, LocalDate endDate);

}