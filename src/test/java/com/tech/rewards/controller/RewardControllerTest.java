package com.tech.rewards.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.tech.rewards.controller.RewardController;
import com.tech.rewards.entity.Customer;
import com.tech.rewards.entity.Transaction;
import com.tech.rewards.repository.CustomerRepository;
import com.tech.rewards.repository.TransactionRepository;

import org.springframework.http.MediaType;

/**
 * Full-stack Integration Test layer for verifying the REST endpoints exposed by {@link RewardController}.
 * <p>
 * This class spins up the complete Spring Application Context context, connects to the underlying 
 * data persistence repositories, and simulates real HTTP request-response cycles via {@link MockMvc}.
 * </p>
 */
@SpringBootTest
@AutoConfigureMockMvc
public class RewardControllerTest {

    /**
     * Engine wrapper used to mock HTTP requests directly into the Spring controller layer.
     */
    @Autowired
    private MockMvc mockMvc;

    /**
     * Real database access repository for transaction record manipulation.
     */
    @Autowired
    private TransactionRepository repository;
    
    /**
     * Real database access repository for managing system customer profiles.
     */
    @Autowired
    private CustomerRepository customerRepository;

    /**
     * Volatile baseline testing target tracking reference.
     */
    private Customer john;

    /**
     * Executed automatically before every distinct test case execution block.
     * Clears all underlying persistent tables to maintain an isolated, idempotent testing state 
     * before seeding standard validation transactional fixtures.
     */
    @BeforeEach
    void setup() {
        repository.deleteAll();
        customerRepository.deleteAll();

        // Instantiate and persist baseline account owner profile
        Customer customerInstance = new Customer();
        customerInstance.setName("John");
        this.john = customerRepository.save(customerInstance);
        
        // Seed mock transactional entries for the registered customer profile
        // Math check: 120 rs -> ((120-100)*2)+50 = 90 pts. 70 rs -> (70-50)*1 = 20 pts. Total = 110 pts.
        repository.saveAndFlush(new Transaction(null, john, BigDecimal.valueOf(120), LocalDate.now().minusDays(5)));
        repository.saveAndFlush(new Transaction(null, john, BigDecimal.valueOf(70), LocalDate.now().minusDays(10)));
    }

    /**
     * Verifies that a valid GET request for a specific customer successfully computes 
     * accurate point balances and returns a well-formed JSON object response payload.
     *
     * @throws Exception if there is an underlying failure processing the mock request
     */
    @Test
    void shouldReturnRewardsForCustomer() throws Exception {
    	
    	Long generatedId = john.getId();
    	String currentMonthYear = LocalDate.now().getMonth()
                .getDisplayName(TextStyle.FULL, Locale.ENGLISH)+" "+ LocalDate.now().getYear();
    	
    	System.out.println("generatedId " + generatedId);

    	mockMvc.perform(get("/api/rewards/" + generatedId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(john.getId()))
                
                // Assert the precise Total Reward Points calculated
                .andExpect(jsonPath("$.totalRewards").value(110))
                
                // Assert the breakdown structure inside the array
                .andExpect(jsonPath("$.monthlyRewards").isArray())
                
                // Assert specific values inside the monthly breakdown array
                .andExpect(jsonPath("$.monthlyRewards[0].monthYear").value(currentMonthYear))
                .andExpect(jsonPath("$.monthlyRewards[0].points").value(110));
    }
   
    /**
     * Verifies that entering a zero or boundary parameter violation path value immediately trips 
     * controller boundary constraints and safely halts processing with a 400 Bad Request structure.
     *
     * @throws Exception if there is an underlying failure processing the mock request
     */
    @Test
    void shouldReturnBadRequestForInvalidCustomerId() throws Exception {

        mockMvc.perform(get("/api/rewards/0"))
                .andExpect(status().isBadRequest());
    }
    
    /**
     * Verifies that the endpoint gracefully responds with an HTTP 404 Not Found 
     * status when a customer profile exists but has no historic transaction records seeded.
     *
     * @throws Exception if there is an underlying failure processing the mock MVC request
     */
    @Test
    void shouldReturnNotFoundWhenCustomerHasNoTransactions() throws Exception {
        // Arrange: Create a brand new customer who has absolutely no transactions seeded
        Customer newCustomer = new Customer();
        newCustomer.setName("Alice");
        newCustomer = customerRepository.save(newCustomer);

        // Act & Assert
        mockMvc.perform(get("/api/rewards/" + newCustomer.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound()); // Asserts HTTP 404 Status
    }
    
    /**
     * Verifies that a date range query successfully aggregates and filters only the 
     * transactions falling strictly within the specified start and end date parameters.
     *
     * @throws Exception if there is an underlying failure processing the mock MVC request
     */
    @Test
    void shouldReturnRewardsForValidDateRange() throws Exception {
        // 1. Clear out the setup transactions to avoid date collisions
        repository.deleteAll();

        // 2. Arrange: Define a crisp target range
        LocalDate targetStart = LocalDate.now().minusDays(15);
        LocalDate targetEnd = LocalDate.now().minusDays(5);

        // Inside range (10 days ago) -> 90 points
        repository.saveAndFlush(new Transaction(null, john, BigDecimal.valueOf(120), LocalDate.now().minusDays(10))); 
        
        // Outside range (20 days ago) -> Will be ignored by the query
        repository.saveAndFlush(new Transaction(null, john, BigDecimal.valueOf(100), LocalDate.now().minusDays(20))); 

        // 3. Act & Assert
        mockMvc.perform(get("/api/rewards/" + john.getId() + "/between-dates")
                .param("startDate", targetStart.toString())
                .param("endDate", targetEnd.toString())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRewards").value(90)); // Will pass perfectly now!
    }
    
    /**
     * Verifies that the endpoint triggers request validation constraints and rejects 
     * malformed requests with an HTTP 400 Bad Request if the end date is chronologically before the start date.
     *
     * @throws Exception if there is an underlying failure processing the mock MVC request
     */
    @Test
    void shouldReturnBadRequestWhenEndDateIsBeforeStartDate() throws Exception {
        // Arrange
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().minusDays(5); // Invalid: End date is before start date

        // Act & Assert
        mockMvc.perform(get("/api/rewards/" + john.getId() + "/between-dates")
                .param("startDate", startDate.toString())
                .param("endDate", endDate.toString()))
                .andExpect(status().isBadRequest()); // Verifies your controller validation blocks it
    }
    
    /**
     * Verifies that an HTTP 404 Not Found response is propagated from the exception handler 
     * when a valid customer ID searches a target window that contains zero transaction records.
     *
     * @throws Exception if there is an underlying failure processing the mock MVC request
     */
    @Test
    void shouldReturnNotFoundWhenNoTransactionsExistInDateRange() throws Exception {
        // Arrange: John has transactions, but we will search a date range where he has none
        LocalDate searchStart = LocalDate.now().plusDays(10);
        LocalDate searchEnd = LocalDate.now().plusDays(20);

        // Act & Assert
        mockMvc.perform(get("/api/rewards/" + john.getId() + "/between-dates")
                .param("startDate", searchStart.toString())
                .param("endDate", searchEnd.toString()))
                .andExpect(status().isNotFound()); // Asserts ResourceNotFoundException drops a 404
    }
    
    /**
     * Verifies that single-parameter URL validation rules catch out-of-bounds inputs, 
     * returning an HTTP 400 Bad Request when the customer identifier is less than one.
     *
     * @throws Exception if there is an underlying failure processing the mock MVC request
     */
    @Test
    void shouldReturnBadRequestWhenCustomerIdIsLessThanOne() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/rewards/0/between-dates")
                .param("startDate", LocalDate.now().minusDays(5).toString())
                .param("endDate", LocalDate.now().toString()))
                .andExpect(status().isBadRequest());
    }
    
    /**
     * Verifies that the framework's method parameter type-mismatch exception handler intercepts 
     * requests immediately when alphabetical data is passed instead of a numeric {@link Long} payload identifier.
     *
     * @throws Exception if there is an underlying failure processing the mock MVC request
     */
    @Test
    void shouldReturnBadRequestWhenCustomerIdIsAlpha() throws Exception {
        // Act & Assert: "abc" cannot be parsed into a Long customerId
        mockMvc.perform(get("/api/rewards/abc")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
    
    /**
     * Verifies that missing required query parameters trigger a missing request parameter exception, 
     * resolving cleanly to an HTTP 400 Bad Request rather than throwing an unhandled null processing error.
     *
     * @throws Exception if there is an underlying failure processing the mock MVC request
     */
    @Test
    void shouldReturnBadRequestWhenRequiredParametersAreMissing() throws Exception {
        // Act & Assert: Providing startDate but missing endDate parameter
        mockMvc.perform(get("/api/rewards/" + john.getId() + "/between-dates")
                .param("startDate", LocalDate.now().toString()))
                .andExpect(status().isBadRequest());
    }
    
    /**
     * Verifies that passing custom dates formatted improperly (e.g., matching MM/DD/YYYY formats 
     * instead of standard ISO-8601 YYYY-MM-DD variations) is rejected early by the web parameter parsing layers.
     *
     * @throws Exception if there is an underlying failure processing the mock MVC request
     */
    @Test
    void shouldReturnBadRequestWhenDateFormatIsInvalid() throws Exception {
        // Act & Assert: Passing an invalid date string format "12/31/2026" instead of "2026-12-31"
        mockMvc.perform(get("/api/rewards/" + john.getId() + "/between-dates")
                .param("startDate", "12/31/2026") 
                .param("endDate", LocalDate.now().toString()))
                .andExpect(status().isBadRequest());
    }
    
    /**
     * Verifies that the global search endpoint successfully yields a valid, paginated response structure 
     * matching Spring Data's core {@link org.springframework.data.domain.Page} format contracts.
     *
     * @throws Exception if there is an underlying failure processing the mock MVC request
     */
    @Test
    void shouldReturnPaginatedRewardsForAllCustomers() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/rewards/getAll")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray()); // Verifies it returns a Spring Data Page format
    }
    
    /**
     * Verifies end-to-end month sorting and data aggregation algorithms across a multiple-month matrix.
     * <p>
     * This integration test confirms that independent monthly transactions are accurately parsed,
     * computed into point values, and returned in chronological order (oldest month first) 
     * inside the JSON array structure.
     * </p>
     *
     * @throws Exception if there is an underlying failure processing the mock MVC request
     */
    @Test
    void shouldAggregateRewardsAcrossMultipleMonths() throws Exception {

        repository.deleteAll();

        LocalDate currentMonth = LocalDate.now();
        LocalDate previousMonth = LocalDate.now().minusMonths(1);
        LocalDate twoMonthsAgo = LocalDate.now().minusMonths(2);

        repository.saveAndFlush(
                new Transaction(null, john,
                        BigDecimal.valueOf(120),
                        currentMonth)); // 90

        repository.saveAndFlush(
                new Transaction(null, john,
                        BigDecimal.valueOf(70),
                        previousMonth)); // 20

        repository.saveAndFlush(
                new Transaction(null, john,
                        BigDecimal.valueOf(100),
                        twoMonthsAgo)); // 50

        String currentMonthYear =
                currentMonth.getMonth()
                        .getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                        + " " + currentMonth.getYear();

        String previousMonthYear =
                previousMonth.getMonth()
                        .getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                        + " " + previousMonth.getYear();

        String twoMonthsAgoYear =
                twoMonthsAgo.getMonth()
                        .getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                        + " " + twoMonthsAgo.getYear();

        mockMvc.perform(get("/api/rewards/" + john.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())

                .andExpect(jsonPath("$.totalRewards").value(160))

                .andExpect(jsonPath("$.monthlyRewards.length()").value(3))

                // oldest month first
                .andExpect(jsonPath("$.monthlyRewards[0].monthYear")
                        .value(twoMonthsAgoYear))
                .andExpect(jsonPath("$.monthlyRewards[0].points")
                        .value(50))

                .andExpect(jsonPath("$.monthlyRewards[1].monthYear")
                        .value(previousMonthYear))
                .andExpect(jsonPath("$.monthlyRewards[1].points")
                        .value(20))

                .andExpect(jsonPath("$.monthlyRewards[2].monthYear")
                        .value(currentMonthYear))
                .andExpect(jsonPath("$.monthlyRewards[2].points")
                        .value(90));
    }
    
    /**
     * Verifies that entering negative integers for pagination arguments triggers internal handler guards 
     * and maps cleanly to an HTTP 400 Bad Request body payload carrying clear validation descriptions.
     *
     * @throws Exception if there is an underlying failure processing the mock MVC request
     */
    @Test
    void shouldReturnBadRequestForNegativePaginationValues() throws Exception {

        mockMvc.perform(get("/api/rewards/getAll")
                .param("page", "-1")
                .param("size", "-10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Page index must not be less than zero"));
    }
}