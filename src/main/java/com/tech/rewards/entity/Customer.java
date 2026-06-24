package com.tech.rewards.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Persistent JPA entity representing a Customer in the rewards system.
 * <p>
 * This entity serves as the primary account owner for tracking transactions and
 * aggregating calculated loyalty milestone reward points.
 * </p>
 */

@Entity
@Table(name = "customer")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

	/**
	 * The unique database primary key identity auto-assigned to the customer.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/**
	 * The legal or registered profile name of the customer.
	 */
	private String name;
}
