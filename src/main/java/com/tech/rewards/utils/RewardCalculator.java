package com.tech.rewards.utils;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

/**
 * Utility component responsible for computing customer loyalty reward points
 * based on transaction purchase amounts.
 * <p>
 * This calculator applies a tiered progressive scoring structure:
 * <ul>
 * <li>2 points for every dollar spent above $100</li>
 * <li>1 point for every dollar spent between $50 and $100</li>
 * <li>0 points for any amount spent at or below $50</li>
 * </ul>
 * </p>
 */
@Component
public class RewardCalculator {

	/**
	 * Calculates the total loyalty reward points earned from a single transaction
	 * amount. Includes rigid boundary validation guards for null and negative
	 * inputs.
	 * <p>
	 * The points are calculated progressively using three distinct spending tiers:
	 * <ul>
	 * <li><b>Tier 1 (Base):</b> $0 - $50 results in 0 points.</li>
	 * <li><b>Tier 2 (Mid):</b> $51 - $100 yields 1 point per dollar spent over
	 * $50.</li>
	 * <li><b>Tier 3 (High):</b> Over $100 yields 2 points per dollar spent over
	 * $100, plus a flat 50 points accumulated from Tier 2.</li>
	 * </ul>
	 * </p>
	 *
	 * @param amount the purchase transaction value represented as a
	 *               {@link BigDecimal}
	 * @return the total calculated integer reward points earned
	 * @throws IllegalArgumentException if the provided amount is null or a negative
	 *                                  value
	 */
	public int calculate(BigDecimal amount) {
		if (amount == null) {
			throw new IllegalArgumentException("Transaction amount cannot be null");
		}

		if (amount.compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalArgumentException("Transaction amount cannot be negative");
		}

		int points = 0;

		if (amount.compareTo(BigDecimal.valueOf(50)) > 0) {
			BigDecimal over50 = amount.subtract(BigDecimal.valueOf(50));
			points += over50.min(BigDecimal.valueOf(50)).intValue();
		}

		if (amount.compareTo(BigDecimal.valueOf(100)) > 0) {
			BigDecimal over100 = amount.subtract(BigDecimal.valueOf(100));
			points += over100.intValue() * 2;
		}

		return points;
	}

	//

}