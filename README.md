# Rewards API (Spring Boot)

[![Java Version](https://img.shields.io/badge/Java-17-orange?logo=openjdk)](https://openjdk.org/projects/jdk17/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-brightgreen?logo=springboot)](https://spring.io/projects/spring-boot)

## Overview

Rewards API is a production-ready Spring Boot REST application built to calculate reward points earned by customers based on their retail purchase transactions. 

The application aggregates data to calculate:
* **Monthly reward points** per customer.
* **Total accumulated reward points** per customer.

### Key Architectural Pillars
* **Layered Architecture:** Clear separation of concerns (Controller ➡️ Service ➡️ Repository).
* **Robust Error Handling:** Centralized global exception interception using `@RestControllerAdvice`.
* **Comprehensive Testing:** High test coverage featuring both localized Unit tests and end-to-end Integration tests.

---

##  Reward Calculation Rules

Reward points are allocated based on a tiered threshold system per transaction:
* **2 points** for every dollar spent above **$100**.
* **1 point** for every dollar spent between **$50** and **$100**.

### Scenario Example
For a transaction amount of **$120**:
* Points for the tier above $100:  
  $$2 \times (120 - 100) = 40 \text{ points}$$
* Points for the tier between $50 and $100:  
  $$1 \times (100 - 50) = 50 \text{ points}$$
* **Total Earned** = **90 points**

---

##  Technologies & Tooling

* **Language:** Java 17
* **Framework:** Spring Boot 3.x (Spring Web, Spring Data JPA)
* **Database:** H2 In-Memory Database
* **Build Tool:** Maven
* **Testing:** JUnit 5, Mockito, MockMvc

---

##  Project Structure

```text
src
├── main
│   └── java/com/example/rewards
│       │
│       ├── config
│       │   └── DataLoader.java
│       ├── controller
│       │   └── RewardController.java
│       ├── service
│       │   ├── RewardService.java
│       │   └── impl
│       │       └── RewardServiceImpl.java
│       ├── repository
│       │   ├── CustomerRepository.java
│       │   └── TransactionRepository.java
│       ├── entity
│       │   ├── Customer.java
│       │   └── Transaction.java
│       ├── dto
│       │   ├── MonthlyReward.java
│       │   ├── RewardResponse.java
│       │   └── ErrorResponse.java
│       ├── exception
│       │   ├── GlobalExceptionHandler.java
│       │   └── ResourceNotFoundException.java
│       ├── utils
│       │   └── RewardCalculator.java
│       └── RewardsApiApplication.java
│
└── test
    └── java/com/example/rewards
        ├── controller
        │   └── RewardControllerIT.java
        └── service
            ├── RewardServiceTest.java
            └── RewardServiceImplTest.java
```

**API Specification**
**Get Reward Details by Customer ID**
**Endpoint:** /api/rewards/{customerId}

**Method:** GET

**Content-Type:** application/json

**Example Request**
```http
GET /api/rewards/1 HTTP/1.1
Host: localhost:8080
```

Example Response (200 OK)
```
{
  "customerId": 1,
  "customerName": "John Doe",
  "monthlyRewards": [
    {
      "month": "May 2026",
      "points": 115
    },
    {
      "month": "June 2026",
      "points": 250
    }
  ],
  "totalRewards": 365
}
```
**Get Rewards for All Customers (Paginated)**
**Endpoint:** /api/rewards/getAll
**Method:** GET
**Query Parameters:**
Parameter	Type	Default	   Description
page	int    	  0        	 Page number
size	int	      10	       Number of records per page

**Example Request**
```http
GET /api/rewards/getAll?page=0&size=10 HTTP/1.1
Host: localhost:8080
```

Example Response (200 OK)
```
```json
{
  "content": [
    {
      "customerId": 1,
      "customerName": "John",
      "monthlyRewards": [
        {
          "monthYear": "May 2026",
          "points": 250
        },
        {
          "monthYear": "June 2026",
          "points": 120
        }
      ],
      "totalRewards": 370
    },
    {
      "customerId": 2,
      "customerName": "Alice",
      "monthlyRewards": [
        {
          "monthYear": "April 2026",
          "points": 45
        },
        {
          "monthYear": "May 2026",
          "points": 70
        },
        {
          "monthYear": "June 2026",
          "points": 160
        }
      ],
      "totalRewards": 275
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "sort": {
      "sorted": false,
      "unsorted": true,
      "empty": true
    },
    "offset": 0,
    "paged": true,
    "unpaged": false
  },
  "last": true,
  "totalElements": 2,
  "totalPages": 1,
  "first": true,
  "size": 10,
  "number": 0,
  "sort": {
    "sorted": false,
    "unsorted": true,
    "empty": true
  },
  "numberOfElements": 2,
  "empty": false
}
```
**Features:**
Supports pagination
Calculates rewards for all customers
Returns paged results using Spring Data Page<T>

**Get Rewards by Custom Date Range**
**Endpoint:** /api/rewards/{customerId}/between-dates
**Method:** GET

**Query Parameters:**
Parameter	     Type	        Required	    Description
startDate	     LocalDate	  Yes	          Start date (YYYY-MM-DD)
endDate        LocalDate	  Yes        	  End date (YYYY-MM-DD)

**Example Request**
```http
GET /GET /api/rewards/1/between-dates?startDate=2026-05-01&endDate=2026-06-30  HTTP/1.1
Host: localhost:8080
```
Example Response (200 OK)
```
```json
{
  "customerId": 1,
  "customerName": "John Doe",
  "monthlyRewards": [
    {
      "month": "May 2026",
      "points": 115
    },
    {
      "month": "June 2026",
      "points": 250
    }
  ],
  "totalRewards": 365
}
```
**Validation Rules**
customerId must be greater than or equal to 1.
endDate must not be earlier than startDate.
Invalid date ranges return a 400 Bad Request.

## Error Handling

The application uses a centralized GlobalExceptionHandler (@RestControllerAdvice) to provide consistent error responses for:

- ResourceNotFoundException
- IllegalArgumentException
- Validation failures
- Unexpected server errors

Standardized ErrorResponse DTOs are returned with timestamp, status code, and descriptive error messages.

## Database & Sample Data

### H2 Console Configuration
The application leverages an embedded H2 database initialized with sample transaction patterns on startup.

Sample customers and transactions are automatically seeded during application startup using the DataLoader component (src/main/java/com/example/rewards/config/DataLoader.java).

The data is generated programmatically using LocalDate.now().minusDays(...), ensuring transaction dates always remain relevant for reward calculations and date-range queries.

* **Console URL:** http://localhost:8080/h2-console
* **JDBC URL:** jdbc:h2:mem:rewardsdb
* **Username:** sa
* **Password:** (Leave blank)

### Verification Query
```sql
SELECT * FROM TRANSACTION;
```
**Testing Strategy**
The test suite ensures application reliability across edge cases (e.g., negative amounts, missing IDs, null values).

**Unit Testing (JUnit 5 & Mockito)**
Focuses on validating the reward calculation algorithm in RewardServiceTest.

Covered scenarios include:

Amounts below $50
Amounts between $50 and $100
Amounts above $100
Boundary values ($50, $100, $101)
Null amount validation
Negative amount validation

Run tests:

mvn test
```bash
mvn test
```
**Service Layer Testing (Mockito)**
RewardServiceImplTest uses Mockito to isolate business logic from repository dependencies.

Covered scenarios include:

Successful reward calculation
Empty transaction results
Custom date-range reward retrieval
Repository exception handling
Pagination and reward aggregation
 
**Integration Testing (@SpringBootTest & MockMvc)**
RewardControllerIT validates the complete request-response lifecycle, including:

Endpoint routing
Request validation
HTTP status codes
JSON serialization/deserialization
End-to-end reward calculation

**Verifies the full request-response lifecycle, routing, HTTP status codes, and serialization accuracy in RewardControllerIT.**

**Getting Started**
**Prerequisites**

* **JDK 17 or higher**
* **Maven 3.x Installed**

**Setup Instructions**
**1. Clone the repository:**

```bash
**git clone <your-github-repository-url>**
**cd rewards-api**
```
**2. Build and package the application:**

```bash
**mvn clean install**
```
**3. Run the application:**

```bash
**mvn spring-boot:run**
```
**The server will start up locally on http://localhost:8080.**

**Roadmap / Future Improvements**

* **Add Swagger/OpenAPI 3 documentation support for easier API interactive exploration.**
* **Externalize database configuration to support persistent profiles like PostgreSQL/MySQL.**
* **Add containerization layer via a Dockerfile.**
* **Introduce Request Validation rules (@Valid, @NotNull, @Min).**
* **Implement security contexts via Spring Security & JWT.**

**Configuration Files Location**

```text
**src/main/java/com/example/rewards/config**
**├── config**
**└── DataLoader.java**

