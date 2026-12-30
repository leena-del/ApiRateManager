# ApiRateManager – Payment Gateway API Rate Limiting Simulator

ApiRateManager is a full-stack educational application that demonstrates how rate-limiting algorithms protect payment gateway APIs from excessive requests.

The application is developed using **Java, Spring Boot, React.js, and PostgreSQL**.

It implements four rate-limiting algorithms, provides an interactive payment simulation dashboard, visualizes algorithm behavior using virtual time, and compares algorithm performance through JVM benchmarking.

---

## Problem Statement

Payment gateway APIs handle numerous transactions from different merchants.

Without proper rate limiting:

- Excessive requests may overload backend services.
- A single merchant may consume too many server resources.
- Sudden traffic spikes can reduce application performance.
- Legitimate users may experience delays.
- API infrastructure may become unstable.

ApiRateManager addresses these challenges by demonstrating different rate-limiting techniques and their performance characteristics.

---

## Real-World Use Case

Consider a payment gateway that processes requests from multiple merchants.

Each merchant is assigned a request limit.

For example:

- Merchant ID: `Merchant1`
- Request Limit: 5 requests
- Time Window: 10 seconds

When a merchant sends a payment request:

1. The backend receives the request.
2. The selected rate-limiting algorithm checks the merchant's request history.
3. If the request is within the configured limit, it is allowed.
4. Otherwise, the request is blocked.
5. The transaction result is stored in PostgreSQL.
6. The dashboard displays updated transaction statistics.

### HTTP Responses

| Status | Description |
|---|---|
| 200 OK | Payment request allowed |
| 429 Too Many Requests | Payment request blocked |

**Note:** This project simulates payment processing. It does not transfer real money.

---

## Technologies Used

### Backend

- Java 17
- Spring Boot 4.2.0
- Spring Web MVC
- Spring Data JPA
- Hibernate
- Maven
- Jakarta Validation
- Lombok

### Frontend

- React.js 19
- JavaScript
- HTML5
- CSS3
- Vite
- Axios
- Recharts

### Database

- PostgreSQL

### Development Tools

- Eclipse IDE
- Visual Studio Code
- Git
- GitHub

---

## Key Features

### 1. Payment Gateway Simulation

Users can simulate payment requests by entering:

- Merchant ID
- Payment Amount
- Rate-Limiting Algorithm

The backend evaluates each request and returns an appropriate response.

Supported payment algorithms:

- Fixed Window
- Sliding Window
- Token Bucket

### 2. Dashboard Analytics

The dashboard displays:

- Total Requests
- Allowed Requests
- Blocked Requests
- Success Rate
- Blocked Rate

These statistics are calculated using transaction records stored in PostgreSQL.

### 3. Live Algorithm Visualizer

The application provides an interactive visualizer to understand how rate-limiting algorithms work.

Features include:

- Send individual requests
- Send 10-request bursts
- Advance simulated time
- Reset the simulation
- View allowed and blocked decisions
- Inspect algorithm state
- View request timelines

The visualizer uses virtual timestamps rather than real-time delays.

### 4. Algorithm Benchmarking

The application compares four algorithms:

1. Naive Rate Limiter
2. Fixed Window
3. Sliding Window
4. Token Bucket

Performance metrics include:

- Total Requests
- Allowed Requests
- Blocked Requests
- Execution Time
- Average Latency
- Throughput
- P95 Latency
- P99 Latency
- Maximum Latency
- Estimated Heap Memory Change

### 5. Transaction Management

The application stores simulated payment transactions in PostgreSQL.

Users can:

- Retrieve all transactions
- Filter transactions by merchant ID
- Filter transactions by algorithm
- Filter transactions by status

---

## Rate-Limiting Algorithms

### 1. Fixed Window Counter

The Fixed Window algorithm divides time into fixed intervals.

For example:

- Window Duration: 10 seconds
- Request Limit: 5

A merchant can send up to five requests during each window.

When a new window begins, the counter resets.

**Implementation:**

The application uses a HashMap to maintain separate counters for each merchant.

**Advantages:**

- Simple implementation
- Fast request processing
- Constant memory per merchant

**Limitations:**

- Vulnerable to boundary bursts
- Requests near adjacent window boundaries may exceed the intended rolling-window limit

**Time Complexity:** O(1) average

**Space Complexity:** O(1) per merchant

---

### 2. Sliding Window Counter

The Sliding Window Counter improves upon the Fixed Window algorithm by considering request counts from both the current and previous windows.

**Formula:**

Estimated Requests = Previous Count × (1 - Elapsed Time / Window Size) + Current Count

The algorithm uses a weighted estimate to determine whether a request should be allowed.

**Advantages:**

- Reduces boundary bursts
- Uses constant memory
- Provides smoother request distribution

**Limitations:**

- Uses an approximation
- May differ from an exact sliding-window calculation

**Time Complexity:** O(1) average

**Space Complexity:** O(1) per merchant

---

### 3. Token Bucket

The Token Bucket algorithm maintains a bucket containing a fixed number of tokens.

Each accepted request consumes one token.

Tokens are replenished based on elapsed time.

**Formula:**

New Tokens = (Elapsed Time / 1000) × Refill Rate

**Configuration:**

- Bucket Capacity: 5 tokens
- Refill Rate: 0.5 tokens per second

**Advantages:**

- Supports controlled bursts
- Allows gradual token replenishment
- Maintains a long-term average request rate

**Limitations:**

- Requires token-state management
- Burst behavior depends on bucket capacity

**Time Complexity:** O(1) average

**Space Complexity:** O(1) per merchant

---

### 4. Naive Sliding Window Log

The Naive Rate Limiter stores timestamps of accepted requests.

When a new request arrives:

1. Expired timestamps are removed.
2. Remaining requests are counted.
3. The request is allowed if the count is below the configured limit.
4. Otherwise, it is blocked.

**Advantages:**

- Provides exact rolling-window enforcement for chronological requests
- Easy to understand

**Limitations:**

- Requires storing request timestamps
- Scanning timestamps becomes expensive as the number of stored requests increases

**Time Complexity:** O(N)

**Space Complexity:** O(N) per merchant

The Naive Rate Limiter is used as a benchmark baseline.

---

## Algorithm Complexity Comparison

| Algorithm | Time Complexity | Space per Merchant | Boundary Handling |
|---|---|---|---|
| Fixed Window | O(1) | O(1) | Vulnerable to boundary bursts |
| Sliding Window | O(1) | O(1) | Reduces boundary bursts |
| Token Bucket | O(1) | O(1) | Allows controlled bursts |
| Naive Sliding Window | O(N) | O(N) | Exact rolling window |

---

## Project Architecture

The application follows a layered architecture.

**Frontend Layer**

React.js provides the user interface for payment simulation, dashboard analytics, algorithm visualization, and benchmarking.

**Controller Layer**

Spring Boot REST controllers receive HTTP requests and return responses.

**Service Layer**

Service classes implement payment processing, rate-limiting management, transaction operations, and benchmarking.

**Rate Limiter Layer**

Contains the implementations of Fixed Window, Sliding Window, Token Bucket, and Naive Sliding Window algorithms.

**Repository Layer**

Spring Data JPA manages database operations.

**Database Layer**

PostgreSQL stores simulated payment transaction records.

---

## Project Folder Structure

```text
apiratemanager/
│
├── pom.xml
├── mvnw
├── mvnw.cmd
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/bz/apiratemanager/
│       │       │
│       │       ├── ApiratemanagerApplication.java
│       │       │
│       │       ├── benchmark/
│       │       │   ├── BenchMarkRequest.java
│       │       │   ├── BenchmarkResult.java
│       │       │   └── BenchmarkService.java
│       │       │
│       │       ├── config/
│       │       │   └── CorsConfig.java
│       │       │
│       │       ├── controller/
│       │       │   ├── BenchmarkController.java
│       │       │   ├── DashboardController.java
│       │       │   ├── PaymentController.java
│       │       │   ├── TransactionController.java
│       │       │   └── VisualizerController.java
│       │       │
│       │       ├── dto/
│       │       │   ├── DashboardSummary.java
│       │       │   ├── PaymentRequest.java
│       │       │   ├── PaymentResponse.java
│       │       │   └── TransactionRecord.java
│       │       │
│       │       ├── exception/
│       │       │   └── GlobalExceptionHandler.java
│       │       │
│       │       ├── limiter/
│       │       │   ├── FixedWindowRateLimiter.java
│       │       │   ├── NaiveRateLimiter.java
│       │       │   ├── RateLimiter.java
│       │       │   ├── SlidingWindowRateLimiter.java
│       │       │   └── TokenBucketRateLimiter.java
│       │       │
│       │       ├── repository/
│       │       │   └── TransactionRepository.java
│       │       │
│       │       ├── service/
│       │       │   ├── PaymentService.java
│       │       │   ├── RateLimiterService.java
│       │       │   └── TransactionService.java
│       │       │
│       │       └── visualizer/
│       │           ├── VisualizerService.java
│       │           └── VisualizerStepRequest.java
│       │
│       └── resources/
│           └── application.properties
│
└── api_rate_manager_frontend/
    ├── public/
    ├── src/
    │   ├── assets/
    │   ├── App.jsx
    │   ├── App.css
    │   ├── index.css
    │   └── main.jsx
    │
    ├── package.json
    ├── package-lock.json
    ├── vite.config.js
    └── index.html
```

---

## REST API Documentation

**Local Backend URL:** `http://localhost:8080`

### Payment API

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/payments` | Process a simulated payment |

**Example Request:**

```json
{
  "merchantId": "Merchant1",
  "amount": 500,
  "algorithm": "FIXED_WINDOW"
}
```

**Example Successful Response:**

```json
{
  "merchantId": "Merchant1",
  "amount": 500,
  "algorithm": "FIXED_WINDOW",
  "allowed": true,
  "message": "Payment request allowed. Simulated payment successful.",
  "transactionId": "TXN-generated-uuid"
}
```

### Dashboard API

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/dashboard/summary` | Retrieve dashboard statistics |

### Transaction APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/transactions` | Retrieve all transactions |
| GET | `/api/transactions/filter` | Filter transaction records |

**Example:**

```text
/api/transactions/filter?merchantId=Merchant1&status=SUCCESS
```

### Benchmark API

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/benchmark/compare` | Compare rate-limiting algorithms |

**Example:**

```text
/api/benchmark/compare?limit=5&windowSize=10000&totalRequests=10000
```

### Visualizer APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/visualizer/step` | Execute one simulation request |
| POST | `/api/visualizer/advance` | Advance simulated time |
| DELETE | `/api/visualizer/{sessionId}` | Reset visualization session |

**Example Request:**

```json
{
  "sessionId": "demo-session",
  "merchantId": "Merchant1",
  "algorithm": "TOKEN_BUCKET",
  "timestamp": 1000
}
```

---

## Benchmark Implementation

The benchmarking system compares four rate-limiting algorithms using identical request datasets.

### Benchmark Configuration

| Parameter | Value |
|---|---|
| Total Requests | 10,000 |
| Request Limit | 5 |
| Window Size | 10 seconds |
| Request Interval | 10 milliseconds |
| JVM Warm-up Passes | 3 |
| Measured Runs | 7 |

### Benchmark Process

1. Generate a common request dataset.
2. Initialize each rate-limiting algorithm.
3. Perform three JVM warm-up passes.
4. Execute seven measured benchmark runs.
5. Calculate execution time using `System.nanoTime()`.
6. Calculate average request latency.
7. Calculate P95 and P99 latency.
8. Measure throughput.
9. Estimate heap memory changes.
10. Return results to the React dashboard.

### Benchmark Metrics

**Execution Time**

Measures the time required to process benchmark requests.

**Average Latency**

Measures the average processing time per request.

**Throughput**

Measures the number of requests processed per second.

**P95 Latency**

Indicates the latency at or below which 95% of requests complete.

**P99 Latency**

Indicates the latency at or below which 99% of requests complete.

**Maximum Latency**

Represents the slowest measured request.

**Memory Usage**

Estimates changes in JVM heap usage during benchmark execution.

Benchmark results may vary depending on system performance, JVM optimization, and garbage collection.

---

## Installation and Setup

### Prerequisites

Install the following:

- Java JDK 17
- Maven
- PostgreSQL
- Node.js
- npm
- Eclipse IDE or Visual Studio Code

### Step 1: Clone the Repository

```bash
git clone YOUR_REPOSITORY_URL
```

Navigate to the project directory:

```bash
cd apiratemanager
```

### Step 2: Configure PostgreSQL

Open PostgreSQL or pgAdmin.

Create a database:

```sql
CREATE DATABASE api_rate_manager;
```

### Step 3: Configure Spring Boot

Open:

```text
src/main/resources/application.properties
```

Configure:

```properties
spring.application.name=apiratemanager

spring.datasource.url=jdbc:postgresql://localhost:5432/api_rate_manager
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

Set the `DB_PASSWORD` environment variable to your local PostgreSQL password before starting the backend.

### Step 4: Run Spring Boot Backend

Open the project in Eclipse.

Locate:

```text
ApiratemanagerApplication.java
```

Right-click the file and select:

```text
Run As → Spring Boot App
```

Alternatively, run the backend using Maven.

**Windows:**

```bash
mvnw.cmd spring-boot:run
```

**macOS/Linux:**

```bash
./mvnw spring-boot:run
```

The backend normally runs at:

```text
http://localhost:8080
```

### Step 5: Run React Frontend

Open a terminal inside:

```text
api_rate_manager_frontend
```

Install dependencies:

```bash
npm install
```

Start the frontend:

```bash
npm run dev
```

Open:

```text
http://localhost:5173
```

Ensure the frontend API configuration points to the running Spring Boot backend.

---

## Running Tests

### Backend Tests

Run:

```bash
mvn test
```

Or use the Maven Wrapper:

```bash
mvnw.cmd test
```

### Frontend Build

```bash
npm run build
```

### Frontend Linting

```bash
npm run lint
```

---

## Design Decisions

### 1. Per-Merchant Rate Limiting

Each rate limiter maintains independent request state for different merchants.

This prevents one merchant's request count from directly affecting another merchant's quota.

### 2. In-Memory Rate Limiter State

The rate-limiting algorithms use Java collections to store counters and token balances.

This keeps the implementation simple and suitable for educational demonstrations.

### 3. PostgreSQL Transaction Persistence

Simulated payment transaction records are stored using Spring Data JPA.

This allows the dashboard to retrieve transaction history and calculate statistics.

### 4. Virtual Time Simulation

The algorithm visualizer uses virtual timestamps instead of waiting in real time.

This allows users to experiment with time windows and token refills instantly.

### 5. Isolated Visualizer

The visualizer maintains separate simulation state.

Visualizer requests do not modify actual payment transaction history.

### 6. JVM Benchmarking

The benchmark service uses repeated measurements and JVM warm-up passes to compare algorithm performance.

---

## Limitations

- Rate-limiting state is stored in memory.
- State resets when the backend restarts.
- Rate-limiting state is not distributed across multiple servers.
- Sliding Window Counter uses an approximation.
- The application simulates payments rather than processing real financial transactions.
- Benchmark results depend on JVM and system conditions.
- Heap memory measurements are estimates rather than exact allocations.
- Some limiter implementations require additional synchronization for concurrent production workloads.
- Transaction filtering currently loads records into application memory.

---

## Future Enhancements

- Redis-based distributed rate limiting
- Merchant-specific rate-limit configuration
- Authentication and authorization
- Improved concurrency handling
- Database-side transaction filtering
- Pagination for transaction history
- Additional benchmark traffic patterns
- More detailed performance analytics
- Automated algorithm tests
- Configurable rate-limiting policies

---

## Conclusion

ApiRateManager demonstrates how rate-limiting algorithms can protect payment gateway APIs from excessive traffic.

By combining Java Spring Boot, React.js, PostgreSQL, interactive algorithm visualization, and performance benchmarking, the project provides a practical environment for understanding API rate limiting and backend performance optimization.

The application is designed for educational purposes and can serve as a foundation for more advanced API traffic management systems.
