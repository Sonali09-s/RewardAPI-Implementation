package com.tech.rewards.dto.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * Main summary Data Transfer Object containing a customer's total loyalty milestone profiles.
 * Houses the aggregated point scores alongside a chronological month-by-month breakdown list.
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RewardResponse {

    private Long customerId;
    private String customerName;
    private List<MonthlyReward> monthlyRewards;
    private Long totalRewards;

    
}
