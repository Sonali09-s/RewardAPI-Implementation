package com.tech.rewards.service;

import java.math.BigDecimal;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.tech.rewards.utils.RewardCalculator;

/**
 * Unit test suite verifying the mathematical accuracy of the
 * {@link RewardCalculator}.
 * <p>
 * This class isolates and validates the core reward point tier algorithms
 * against various boundary inputs, including exact thresholds, values just
 * above boundaries, zero limits, and invalid parameters (null or negative
 * values).
 * </p>
 */
class RewardServiceTest {

	/**
	 * Stateless utility instance used to run reward point calculations.
	 */
	private final RewardCalculator rewardService = new RewardCalculator();

	/**
	 * Verifies standard point calculation for an amount significantly above the
	 * major 100 unit threshold.
	 * <p>
	 * Math breakdown for 120 units:
	 * <ul>
	 * <li>Amount over 100: {@code (120 - 100) * 2 = 40 points}</li>
	 * <li>Amount between 50 and 100: {@code (100 - 50) * 1 = 50 points}</li>
	 * <li>Total expected: {@code 40 + 50 = 90 points}</li>
	 * </ul>
	 * </p>
	 */
	@Test
	void shouldCalculateRewardsCorrectly() {

		long points = rewardService.calculate(BigDecimal.valueOf(120));

		Assertions.assertEquals(90, points);

	}

	/**
	 * Verifies point calculation for an amount sitting inside the single-multiplier
	 * tier (between 50 and 100 units).
	 * <p>
	 * Math breakdown for 70 units:
	 * <ul>
	 * <li>Amount over 50: {@code (70 - 50) * 1 = 20 points}</li>
	 * </ul>
	 * </p>
	 */
	@Test
	void shouldCalculateRewardsForBetween50And100() {
		Assertions.assertEquals(20, rewardService.calculate(BigDecimal.valueOf(70)));
	}

	/**
	 * Verifies that any transaction value strictly below the base 50 unit tier
	 * milestone yields zero reward points.
	 */
	@Test
	void shouldReturnZeroForBelow50() {
		Assertions.assertEquals(0, rewardService.calculate(BigDecimal.valueOf(40)));
	}

	/**
	 * Verifies that passing a negative transaction value violates business
	 * constraints and causes an immediate argument violation exception.
	 */
	@Test
	void shouldThrowExceptionForNegativeAmount() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> rewardService.calculate(BigDecimal.valueOf(-10)));
	}

	/**
	 * Verifies the exact lower boundary constraint behavior at 50 units.
	 * <p>
	 * Because points are only calculated for values strictly *over* 50 units, an
	 * exact purchase value of 50 must result in 0 points.
	 * </p>
	 */
	@Test
	void shouldReturnZeroForExactly50() {
		// $50 exactly should not earn points (only amounts *over* $50 do)
		Assertions.assertEquals(0, rewardService.calculate(BigDecimal.valueOf(50)));
	}

	/**
	 * Verifies the exact intermediate boundary constraint behavior at 100 units.
	 * <p>
	 * Math breakdown for exactly 100 units:
	 * <ul>
	 * <li>Amount over 50: {@code (100 - 50) * 1 = 50 points}</li>
	 * </ul>
	 * </p>
	 */
	@Test
	void shouldCalculateRewardsForExactly100() {
		// $100 exactly gets 1 point per dollar for the amount over $50
		// Math: (100 - 50) * 1 = 50 points
		Assertions.assertEquals(50, rewardService.calculate(BigDecimal.valueOf(100)));
	}

	/**
	 * Verifies behavior immediately above the upper tier boundary condition to
	 * ensure the double-points multiplier engages seamlessly.
	 * <p>
	 * Math breakdown for 101 units:
	 * <ul>
	 * <li>Amount over 100: {@code (101 - 100) * 2 = 2 points}</li>
	 * <li>Amount between 50 and 100: {@code (100 - 50) * 1 = 50 points}</li>
	 * <li>Total expected: {@code 2 + 50 = 52 points}</li>
	 * </ul>
	 * </p>
	 */
	@Test
	void shouldCalculateRewardsJustAbove100() {
		// Testing $101 checks that the 2x multiplier triggers correctly past the
		// boundary
		// Math: (101 - 100) * 2 + (50 * 1) = 2 + 50 = 52 points
		Assertions.assertEquals(52, rewardService.calculate(BigDecimal.valueOf(101)));
	}

	/**
	 * Verifies that passing a {@code null} reference is intercepted safely by
	 * validation checks to protect downstream business logic streams from
	 * generating unhandled runtime exceptions.
	 */
	@Test
	void shouldThrowExceptionForNullAmount() {
		// Ensures the system rejects null gracefully with an exception instead of
		// crashing with a NullPointerException
		Assertions.assertThrows(IllegalArgumentException.class, () -> rewardService.calculate(null));
	}

	/**
	 * Verifies that fractional purchase amounts (paise/cents) are handled strictly
	 * by truncating down to the nearest whole integer value rather than rounding
	 * up.
	 * <p>
	 * This test case guarantees that an amount like 100.99 is assessed strictly as
	 * 100 units (yielding exactly 50 points), and a boundary amount like 50.50
	 * stays at the 50 unit baseline threshold instead of improperly rounding up to
	 * 51 (yielding 0 points).
	 * </p>
	 */
	@Test
	void shouldTruncateFractionalAmountsCorrectly() {
		// $100.99 should be evaluated as $100 for points, yielding exactly 50 points
		Assertions.assertEquals(50, rewardService.calculate(BigDecimal.valueOf(100.99)));

		// $50.50 should not round up to $51; it stays at the $50 threshold, yielding 0
		// points
		Assertions.assertEquals(0, rewardService.calculate(BigDecimal.valueOf(50.50)));
	}

	/**
	 * Verifies that the calculation logic is idempotent and precise regardless of
	 * the mathematical scale (number of trailing fractional decimal zeros) attached
	 * to the incoming {@link BigDecimal} object.
	 * <p>
	 * This simulates scenarios where highly precise transaction entries are
	 * streamed or pulled directly from institutional database tables (e.g.,
	 * matching a value structurally representing {@code 120.000000} vs standard
	 * {@code 120}), ensuring scale variations do not disrupt conditional arithmetic
	 * comparisons.
	 * </p>
	 */
	@Test
	void shouldCalculateAccuratelyRegardlessOfBigDecimalScale() {
		// High-precision scale representing currency data streaming from a DB
		BigDecimal complexScaleAmount = new BigDecimal("120.000000");
		Assertions.assertEquals(90, rewardService.calculate(complexScaleAmount));
	}
}