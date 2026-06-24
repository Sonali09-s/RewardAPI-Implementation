package com.tech.rewards.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object representing the reward points accumulated within a specific calendar month.
 * Used as a nested component inside the comprehensive reward profile response.
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyReward {

    private String monthYear;
    private Long points;

    
}
