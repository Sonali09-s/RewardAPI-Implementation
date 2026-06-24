package com.tech.rewards.controller;

import jakarta.validation.constraints.Min;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tech.rewards.dto.response.RewardResponse;
import com.tech.rewards.service.RewardService;

/**
 * REST Controller that exposes endpoints for retrieving customer reward points.
 * Provides metrics on total points earned and monthly breakdowns.
 */
@RestController
@RequestMapping("/api/rewards")
@Validated
@Slf4j
public class RewardController {

    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    /**
     * Retrieves the calculated reward points summary for a specific customer.
     *
     * @param customerId the unique database ID of the customer, must be greater than or equal to 1
     * @return ResponseEntity containing the RewardResponse DTO with calculations and monthly breakdown
     */
    @GetMapping("/{customerId}")
    public ResponseEntity<RewardResponse> getRewards(
            @PathVariable @Min(1) Long customerId) {

    	log.info("--------- Inside the controller method for get Transactions by customerId for customerId  ------------- ",customerId);
        return ResponseEntity.ok(rewardService.getRewardsByCustomer(customerId));
    }
    
    /**
     * Retrieves a paginated list of reward point calculations for all customers in the system.
     *
     * @param page the zero-based page index to retrieve (defaults to 0)
     * @param size the size of the page to be returned (defaults to 10)
     * @return a {@link Page} container holding the calculated RewardResponse objects
     */
    @GetMapping("/getAll")
    public Page<RewardResponse> getAllRewards(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size){
		return rewardService.getAllRewards(page, size);
    	
    }
    
    /**
     * Retrieves the reward points summary for a specific customer within a custom date range.
     *
     * @param customerId the unique database ID of the customer, must be greater than or equal to 1
     * @param startDate the beginning boundary date of the search window (ISO format: YYYY-MM-DD)
     * @param endDate the final cutoff boundary date of the search window (ISO format: YYYY-MM-DD)
     * @return ResponseEntity containing the custom calculation summary window profile
     */
    @GetMapping("/{customerId}/between-dates")
    public ResponseEntity<RewardResponse> getRewardsByDateRange(
            @PathVariable @Min(1) Long customerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

    	 if (endDate.isBefore(startDate)) {
    	        throw new IllegalArgumentException(
    	                "End date must be greater than or equal to start date");
    	    }
    	
        return ResponseEntity.ok(rewardService.getRewardsByCustomerAndDateRange(customerId, startDate, endDate));
    }
}
