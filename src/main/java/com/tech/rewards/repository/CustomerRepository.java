package com.tech.rewards.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tech.rewards.entity.Customer;

/**
 * Data access layer repository interface for managing {@link Customer} entities.
 * <p>
 * Extends {@link JpaRepository} to inherit standardized CRUD functionality and 
 * support server-side dataset pagination and sorting configuration.
 * </p>
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long>  {

}
