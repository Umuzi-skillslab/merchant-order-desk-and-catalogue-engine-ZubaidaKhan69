# PayNest Commerce, Unified Checkout & Smart Routing Platform

## Overview

This project was developed for the PayNest Capstone Project and combines the requirements of:

- Capstone 1: Merchant Order Desk and Catalogue Engine
- Capstone 3: Unified Checkout Across Payment Rails
- Capstone 4: Smart Rail Selection and Transaction Risk

The application provides a lightweight commerce platform that enables merchants to manage products, customers, and orders while supporting:

- Unified checkout across multiple payment rails
- Policy-driven payment routing
- Transaction risk classification
- Audit-friendly routing decisions
 - Capstone 3: Unified Checkout Across Payment Rails
 
The application provides a lightweight commerce system for small merchants to manage products, customers, and orders while supporting a unified checkout process through multiple payment methods.

The solution is built using Java 21, Apache Maven, and JUnit 5 while applying object-oriented principles such as encapsulation, composition, abstraction, polymorphism, and the Open/Closed Principle.

---

## How to Run the Application

Compile the project:

```bash
mvn compile
```

Run all automated tests:

```bash
mvn test
```

Launch the application:

```bash
mvn exec:java
```

---

## Expected Test Output

Run:

```bash
mvn test
```

Expected result:

```text
BUILD SUCCESS
```

Example:

```text
Tests run: 23
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

---

## Commerce Features

### Product Catalogue

Products support:

- Product ID
- Product Name
- Product Price

Example:

```java
Product laptop =
        new Product(
                1,
                "Laptop",
                12000
        );
```

### Customer Management

Customers store:

- Customer ID
- Customer Name
- Email Address

Example:

```java
Customer customer =
        new Customer(
                1,
                "Zubaida Khan",
                "zubaida.khan@umuzi.org"
        );
```

### Order Management

Orders support:

- Multiple order items
- Product quantities
- Item subtotals
- Grand total calculations

Example:

```java
Order order =
        new Order(
                1001,
                customer
        );

order.addItem(laptop, 1);
order.addItem(mouse, 2);
order.addItem(keyboard, 3);
```

---

## Unified Checkout System

### PaymentMethod Interface

The checkout system relies on a common payment contract:

```java
public interface PaymentMethod {

    boolean processPayment(double amount);

    String getPaymentType();
}
```

Supported payment methods:

- CardPayment
- EftPayment
- WalletPayment

### Checkout Workflow

1. Calculate order total
2. Select payment method
3. Process payment
4. Return checkout result
5. Display confirmation

Example:

```java
PaymentMethod paymentMethod =
        new CardPayment();

order.checkout(paymentMethod);
```

---

## Smart Rail Selection & Transaction Risk

### Transaction Domain

Every routable payment attempt is represented by a Transaction.

Example:

```java
Transaction transaction =
        new Transaction(
                new BigDecimal("500.00"),
                "FNB",
                Instant.now()
        );
```

Transaction fields:

- Amount (BigDecimal)
- Bank identifier
- Timestamp

---

## Routing Architecture

The routing engine automatically selects a provider based on:

- Bank support
- Transaction amount
- Provider availability
- Fallback routing rules

Routing decisions produce a RouteDecision containing:

- Selected provider
- Human-readable reason
- Applied rules
- Fallback flag

### Routing Rule Priority

Lower priority values execute first.

| Priority | Rule |
|----------|------|
| 1 | BankSupportRule |
| 2 | AmountRoutingRule |
| 3 | FallbackRule |

---

## Provider Routing Policy

### Provider A

Preferred for low-value transactions.

### Provider B

Preferred for higher-value transactions.

### Routing Threshold

| Amount | Provider |
|----------|-----------|
| Less than R1000 | ProviderA |
| R1000 or more | ProviderB |

---

## Unsupported Bank Policy

When a bank is not supported:

```text
Selected Provider: NONE
Fallback Used: false
Reason: Unsupported bank
```

Fallback routing does not apply.

---

## Fallback Policy

Fallback routing only occurs when:

- The bank is supported
- The preferred provider is unavailable

Example:

```text
Amount: R500
Bank: FNB

ProviderA Supports FNB:
true

ProviderB Supports FNB:
true

Preferred Provider:
ProviderA

ProviderA Available:
false

Selected Provider:
ProviderB

Fallback Used:
true
```

---

## Risk Evaluation

Transactions receive a risk classification based on configurable thresholds defined in RoutingConfig.

| Amount | Risk Level |
|----------|----------|
| Less than R1000 | LOW |
| R1000 - R5000 | MEDIUM |
| Greater than R5000 | HIGH |

Thresholds are configurable through RoutingConfig.

Example:

```java
RiskLevel risk =
        evaluator.evaluate(transaction);
```

---

## Audit Logging

Routing decisions can be reviewed through the DecisionLogger.

Example output:

```text
[ROUTING DECISION]

Provider: ProviderA

Reason:
Low amount transaction routed to ProviderA

Applied Rules:
[BankSupportRule, AmountRoutingRule]

Fallback Used:
false
```

---

## Example Decision Traces

### Scenario 1: Low Amount

```text
Bank:
FNB

Amount:
R500

Applied Rules:
BankSupportRule
AmountRoutingRule

Selected Provider:
ProviderA

Fallback Used:
false

Reason:
Low amount transaction routed to ProviderA
```

### Scenario 2: Unsupported Bank

```text
Bank:
UNKNOWN_BANK

Amount:
R500

Selected Provider:
NONE

Fallback Used:
false

Reason:
Unsupported bank: UNKNOWN_BANK
```

### Scenario 3: Fallback Routing

```text
Bank:
FNB

Amount:
R500

ProviderA Supports Bank:
true

ProviderB Supports Bank:
true

Preferred Provider:
ProviderA

ProviderA Available:
false

Selected Provider:
ProviderB

Fallback Used:
true

Applied Rules:
BankSupportRule
AmountRoutingRule
FallbackRule

Reason:
Primary provider unavailable. Routed to ProviderB as fallback.
```

---

## Testing

The project contains automated JUnit 5 tests covering:

### Domain Tests

- Order total calculation
- Empty order scenarios
- Order validation
- Order item validation
- Collection encapsulation

### Payment Tests

- Polymorphic payment methods
- Payment type verification
- Checkout amount forwarding
- Failed payment handling

### Routing Tests

- Low amount routing
- Unsupported bank handling
- No eligible fallback scenarios
- Successful fallback routing
- Applied-rules audit verification
- RouteDecision audit trail verification

### Risk Tests

- LOW risk evaluation
- MEDIUM risk evaluation
- HIGH risk evaluation
- Medium-risk threshold boundary (R1000.00)
- High-risk threshold boundary (R5000.00)
- High-risk threshold crossing (R5000.01)

---

## Project Structure

```text
src
├── main
│   └── java
│       └── com
│           └── paynestsystem
│               ├── app
│               ├── config
│               ├── domain
│               ├── payment
│               ├── providers
│               ├── risk
│               ├── routing
│               ├── rules
│               └── service
│
└── test
    └── java
        └── com
            └── paynestsystem
                ├── domain
                ├── payment
                ├── risk
                ├── routing
                └── service
```

---

## Design Principles Applied

### Encapsulation

Domain objects protect internal state and validate input.

### Composition

Orders own and manage OrderItems.

### Abstraction

Checkout depends on PaymentMethod and routing depends on RoutingRule.

### Polymorphism

Multiple payment methods and providers can be used through common interfaces.

### Open/Closed Principle

New payment methods, providers, and routing rules can be added with minimal modification to existing code.

---

## Technologies Used

- Java 21
- Apache Maven
- JUnit 5

---

## Author

**Zubaida Khan** 
IMI Trainee Java