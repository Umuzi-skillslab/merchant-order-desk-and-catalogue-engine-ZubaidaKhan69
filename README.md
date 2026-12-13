# PayNest Commerce, Unified Checkout & Smart Routing Platform

## Overview

This project was developed for the PayNest Capstone Project and combines the requirements of:

- Capstone 1: Merchant Order Desk and Catalogue Engine
- Capstone 3: Unified Checkout Across Payment Rails
- Capstone 4: Smart Rail Selection and Transaction Risk

The application provides a lightweight commerce platform that enables merchants to manage products, customers, and orders while supporting:

- Unified checkout across multiple payment methods
- Rule-driven payment provider selection
- Configurable routing priorities
- Provider-bank compatibility validation
- Intelligent fallback routing
- Transaction risk classification
- Explainable risk assessments
- Detailed routing audit trails

The solution uses Java 21, Apache Maven, and JUnit 5.

It demonstrates object-oriented principles including:

- Encapsulation
- Composition
- Abstraction
- Inheritance
- Polymorphism
- Separation of concerns

---

## Technologies Used

| Technology | Purpose |
|------------|---------|
| Java 21 | Application development |
| Apache Maven | Build and dependency management |
| JUnit 5 | Automated unit testing |
| Git | Version control |
| GitHub | Repository hosting |

---

## How to Run the Application

### Prerequisites

Ensure the following are installed:

- Java Development Kit (JDK) 21
- Apache Maven
- Git

### Compile the Project

~~~bash
mvn compile
~~~

### Run Automated Tests

~~~bash
mvn clean test
~~~

### Launch the Application

If the project's Maven execution plugin is configured, run:

~~~bash
mvn exec:java
~~~

Otherwise, run the configured application main class using your IDE.

---

## Build and Test Verification

The last verified successful Maven build reported:

~~~text
Tests run: 36
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
~~~

Additional routing, risk, and auditability tests have since been added.

The latest test total must be confirmed by running:

~~~bash
mvn clean test
~~~

A successful build should report:

~~~text
BUILD SUCCESS
~~~

---

## Commerce Features

### Product Catalogue

Products contain:

- Product ID
- Product name
- Product price

Example:

~~~java
Product laptop = new Product(
        1,
        "Laptop",
        12000
);
~~~

### Customer Management

Customers contain:

- Customer ID
- Customer name
- Email address

Example:

~~~java
Customer customer = new Customer(
        1,
        "Zubaida Khan",
        "zubaida.khan@umuzi.org"
);
~~~

### Order Management

Orders support:

- Multiple order items
- Product quantities
- Item subtotals
- Grand total calculations
- Input validation
- Collection encapsulation

Example:

~~~java
Order order = new Order(1001, customer);

order.addItem(laptop, 1);
order.addItem(mouse, 2);
order.addItem(keyboard, 3);
~~~

The order total is calculated from product prices and quantities.

---

## Unified Checkout System

### PaymentMethod Interface

The checkout system uses a common payment contract:

~~~java
public interface PaymentMethod {

    boolean processPayment(double amount);

    String getPaymentType();
}
~~~

### Supported Payment Methods

- CardPayment
- EftPayment
- WalletPayment

Each payment method implements the same interface.

This allows the checkout process to support different payment methods through polymorphism.

### Checkout Workflow

1. Create an order.
2. Add products to the order.
3. Calculate the order total.
4. Select a payment method.
5. Process the payment.
6. Return the payment result.

Example:

~~~java
PaymentMethod paymentMethod = new CardPayment();

boolean successful = order.checkout(paymentMethod);
~~~

The checkout system can use different payment implementations without changing the order-processing logic.

---

## Smart Rail Selection

### Transaction Domain

Each routable payment attempt is represented by a Transaction.

Example:

~~~java
Transaction transaction = new Transaction(
        new BigDecimal("500.00"),
        "FNB",
        Instant.now()
);
~~~

Transaction information includes:

- Amount stored as BigDecimal
- Bank identifier
- Transaction timestamp

Using BigDecimal provides precise decimal comparisons for routing and risk evaluation.

---

## Rule-Driven Routing Architecture

The routing system uses rules to determine which payment provider should process a transaction.

The routing engine does not directly decide whether an amount should use ProviderA or ProviderB.

Instead, each routing rule defines:

- Whether it matches a transaction
- Its evaluation priority
- Its target payment provider
- Its unique audit identifier

### RoutingRule Interface

~~~java
public interface RoutingRule {

    boolean matches(Transaction transaction);

    int priority();

    String targetProvider();

    String ruleId();
}
~~~

### Routing Process

1. Validate the transaction's bank.
2. Evaluate routing rules in priority order.
3. Identify rules matching the transaction.
4. Obtain the target provider from the matching rule.
5. Check provider availability and bank compatibility.
6. Select the first eligible provider.
7. Evaluate fallback rules if primary routing fails.
8. Evaluate transaction risk.
9. Produce a RouteDecision containing routing and risk information.

### Rule Priority

Lower priority numbers represent higher priority.

| Priority | Rule | Responsibility |
|----------|------|----------------|
| 1 | BankSupportRule | Validate bank support |
| 2 | LowAmountRoutingRule | Handle low-value transactions |
| 3 | HighAmountRoutingRule | Handle high-value transactions |
| 4 | FallbackRule | Select an eligible alternative provider |

The priorities above represent the default rule configuration used in the tests.

The engine evaluates primary routing rules in priority order.

The first eligible matching primary rule determines the selected provider.

Lower-priority rules cannot override a provider already selected by a higher-priority rule.

---

## Provider Routing Configuration

Routing preferences are defined in RoutingConfig.

### Default Routing Threshold

~~~text
Low amount threshold: R1000.00
~~~

### Default Provider Preferences

| Transaction amount | Preferred provider |
|--------------------|-------------------|
| Below R1000.00 | ProviderA |
| R1000.00 or more | ProviderB |

These preferences are configurable.

Example:

~~~java
config.setLowAmountProvider("ProviderA");

config.setHighAmountProvider("ProviderB");
~~~

### LowAmountRoutingRule

This rule matches when:

~~~java
transaction.getAmount()
        .compareTo(config.getLowAmountThreshold()) < 0
~~~

Its target provider comes from:

~~~java
config.getLowAmountProvider()
~~~

Rule ID:

~~~text
LOW_AMOUNT
~~~

### HighAmountRoutingRule

This rule matches when:

~~~java
transaction.getAmount()
        .compareTo(config.getLowAmountThreshold()) >= 0
~~~

Its target provider comes from:

~~~java
config.getHighAmountProvider()
~~~

Rule ID:

~~~text
HIGH_AMOUNT
~~~

The exact threshold amount of R1000.00 is handled by HighAmountRoutingRule.

---

## Provider-Bank Compatibility

A provider may only process transactions for banks it supports.

The supported banks are configured through RoutingConfig.

Example configuration:

~~~java
config.setProviderABanks(
        Set.of("FNB", "ABSA")
);

config.setProviderBBanks(
        Set.of(
                "CAPITEC",
                "NEDBANK",
                "STANDARDBANK"
        )
);
~~~

This is an illustrative configuration, not a permanent restriction on the providers.

### Bank Validation

Before selecting a provider, the routing engine checks:

- Whether the bank is configured as supported
- Whether the candidate provider supports that bank
- Whether the candidate provider is available

A provider cannot be selected solely because it is available.

Bank compatibility must also be satisfied.

---

## Unsupported Bank Policy

If a transaction's bank is unsupported, routing is rejected.

Example:

~~~text
Bank: UNKNOWN_BANK
Amount: R500.00

Selected Provider: NONE
Fallback Used: false

Reason: Unsupported bank: UNKNOWN_BANK
~~~

No payment provider is selected.

The decision still retains risk assessment information and an audit record.

---

## Fallback Routing Policy

Fallback routing is handled by FallbackRule.

Fallback is considered when no eligible primary provider has been selected.

An alternative provider must:

1. Be different from the preferred provider.
2. Be available.
3. Support the transaction's bank.

FallbackRule checks whether an eligible alternative exists and selects the alternative provider.

### Successful Fallback Example

Configuration:

~~~text
Bank: FNB
Amount: R500.00

ProviderA supports FNB: true
ProviderB supports FNB: true

Preferred Provider: ProviderA

ProviderA Available: false
ProviderB Available: true
~~~

Expected decision:

~~~text
Selected Provider: ProviderB

Fallback Used: true

Applied Rules:
[BANK_SUPPORT, LOW_AMOUNT, FALLBACK]

Reason:
Primary provider unavailable or unsupported.
Routed to ProviderB as fallback.
~~~

### No Eligible Fallback Example

Configuration:

~~~text
Bank: FNB
Amount: R500.00

ProviderA supports FNB: true
ProviderB supports FNB: false

ProviderA Available: false
ProviderB Available: true
~~~

Expected decision:

~~~text
Selected Provider: NONE

Fallback Used: false

Reason:
No available providers for routing.
~~~

Although ProviderB is available, it cannot process the transaction because it does not support FNB.

---

## Transaction Risk Evaluation

Every routing decision includes a transaction risk assessment.

Risk classification is performed by BasicRiskEvaluator.

Risk thresholds are configured through RoutingConfig.

### Default Risk Thresholds

| Transaction amount | Risk level |
|--------------------|------------|
| Below R1000.00 | LOW |
| R1000.00 to R5000.00 | MEDIUM |
| Above R5000.00 | HIGH |

### Configurable Thresholds

~~~java
config.setMediumRiskThreshold(
        new BigDecimal("1000.00")
);

config.setHighRiskThreshold(
        new BigDecimal("5000.00")
);
~~~

### RiskEvaluator Interface

The existing interface returns a RiskLevel:

~~~java
RiskLevel risk = evaluator.evaluate(transaction);
~~~

### RiskAssessment

BasicRiskEvaluator also provides an assessment containing:

- RiskLevel
- Human-readable reasons

Example:

~~~java
RiskAssessment assessment =
        evaluator.assess(transaction);
~~~

For a transaction of R10000.00:

~~~text
Risk Level: HIGH

Risk Reasons:
[Amount exceeds high-risk threshold of 5000.00]
~~~

This allows the system to explain why a transaction received a particular risk classification.

Risk evaluation is based on transaction amount in the current implementation.

It does not represent a complete fraud-detection system.

---

## RouteDecision

Every routing attempt produces a RouteDecision.

The decision contains:

- Selected payment provider
- Routing reason
- Applied rule IDs
- Detailed rule evaluations
- Fallback indicator
- Risk level
- Risk reasons

### Decision Information

| Field | Purpose |
|-------|---------|
| selectedProvider | Provider selected for processing |
| reason | Explanation of the routing outcome |
| appliedRules | Rule IDs that influenced the decision |
| evaluatedRules | Detailed rule evaluation records |
| fallbackUsed | Indicates whether fallback was selected |
| riskLevel | LOW, MEDIUM, or HIGH |
| riskReasons | Explanation of the risk classification |

RouteDecision uses defensive copying to protect its audit and risk-reason lists from external modification.

---

## Rule Evaluation Audit Trail

The system records rule evaluation information using RuleEvaluation.

Each record contains:

- Rule ID
- Whether the rule matched
- Whether it selected a provider
- Explanation of the evaluation result

### RuleEvaluation Structure

~~~java
public record RuleEvaluation(
        String ruleId,
        boolean matched,
        boolean selected,
        String reason
) {
}
~~~

### Example Audit Trail

For a successful low-value transaction:

| Rule ID | Matched | Selected | Explanation |
|---------|---------|----------|-------------|
| BANK_SUPPORT | true | false | Bank is supported |
| LOW_AMOUNT | true | true | Selected ProviderA |
| HIGH_AMOUNT | false | false | Rule did not match |
| FALLBACK | false | false | Skipped: primary routing succeeded |

The audit trail distinguishes:

- Rules that matched
- Rules that did not match
- Rules that selected a provider
- Rules skipped because they were unnecessary

Skipped rules are identified by their explanation.

The current RuleEvaluation model uses boolean fields rather than a dedicated SKIPPED status.

---

## Decision Logging

DecisionLogger displays routing and risk information for audit and debugging purposes.

Example output:

~~~text
[ROUTING DECISION]

Provider: ProviderA

Reason: Rule LOW_AMOUNT routed transaction to ProviderA

Applied Rules: [BANK_SUPPORT, LOW_AMOUNT]

Fallback Used: false

Risk Level: LOW

Risk Reasons:
[Amount is below medium-risk threshold of 1000.00]

Rule Evaluations:

BANK_SUPPORT | Matched: true | Selected: false
Reason: Bank is supported

LOW_AMOUNT | Matched: true | Selected: true
Reason: Rule selected ProviderA

HIGH_AMOUNT | Matched: false | Selected: false
Reason: Rule did not match

FALLBACK | Matched: false | Selected: false
Reason: Skipped: primary routing succeeded
~~~

This example illustrates the expected information produced by the revised implementation.

---

## Example Routing Scenarios

### Scenario 1: Low-Value Transaction

~~~text
Bank: FNB
Amount: R500.00

Preferred Provider: ProviderA
ProviderA Available: true
ProviderA Supports FNB: true

Selected Provider: ProviderA

Applied Rules:
[BANK_SUPPORT, LOW_AMOUNT]

Fallback Used: false

Risk Level: LOW

Reason:
Rule LOW_AMOUNT routed transaction to ProviderA
~~~

### Scenario 2: High-Value Transaction

~~~text
Bank: FNB
Amount: R10000.00

ProviderB Supports FNB: true
ProviderB Available: true

Selected Provider: ProviderB

Applied Rules:
[BANK_SUPPORT, HIGH_AMOUNT]

Fallback Used: false

Risk Level: HIGH

Reason:
Rule HIGH_AMOUNT routed transaction to ProviderB
~~~

### Scenario 3: Unsupported Bank

~~~text
Bank: UNKNOWN_BANK
Amount: R500.00

Selected Provider: NONE

Fallback Used: false

Risk Level: LOW

Reason:
Unsupported bank: UNKNOWN_BANK
~~~

### Scenario 4: Successful Fallback

~~~text
Bank: FNB
Amount: R500.00

ProviderA Supports FNB: true
ProviderB Supports FNB: true

ProviderA Available: false
ProviderB Available: true

Selected Provider: ProviderB

Applied Rules:
[BANK_SUPPORT, LOW_AMOUNT, FALLBACK]

Fallback Used: true

Risk Level: LOW

Reason:
Primary provider unavailable or unsupported.
Routed to ProviderB as fallback.
~~~

### Scenario 5: Exact Routing Threshold

~~~text
Bank: FNB
Amount: R1000.00

ProviderB Supports FNB: true
ProviderB Available: true

Selected Provider: ProviderB

Applied Rules:
[BANK_SUPPORT, HIGH_AMOUNT]

Fallback Used: false

Risk Level: MEDIUM

Reason:
Rule HIGH_AMOUNT routed transaction to ProviderB
~~~

---

## Automated Testing

The project uses JUnit 5 to verify domain, checkout, routing, and risk behaviour.

### Domain Tests

- Order total calculations
- Empty orders
- Order validation
- Order item validation
- Collection encapsulation

### Payment Tests

- Polymorphic payment processing
- Payment type verification
- Checkout amount forwarding
- Failed payment handling

### Routing Tests

- Low-amount routing
- High-amount routing
- Unsupported-bank rejection
- Provider-bank compatibility
- Successful fallback routing
- No eligible fallback
- Rule priority ordering
- Competing routing rules
- Exact routing threshold
- Applied rule IDs
- Matched and unmatched rule evaluations
- Fallback rule selection
- Risk information in routing decisions

### Risk Tests

- LOW risk classification
- MEDIUM risk classification
- HIGH risk classification
- R1000.00 boundary
- R5000.00 boundary
- R5000.01 threshold crossing

### RouteDecision Tests

- Provider and reason storage
- Applied-rule storage
- Defensive copying
- Unmodifiable audit lists
- Risk level and reasons
- Rule evaluation storage
- Invalid routing reason validation

### Running the Tests

~~~bash
mvn clean test
~~~

The latest test count should be taken from the actual Maven output after all changes are complete.

---

## Project Structure

~~~text
src/
├── main/
│   └── java/
│       └── com/
│           └── paynestsystem/
│               ├── app/
│               ├── config/
│               │   └── RoutingConfig.java
│               ├── domain/
│               ├── payment/
│               ├── providers/
│               ├── risk/
│               │   ├── RiskLevel.java
│               │   ├── RiskEvaluator.java
│               │   ├── BasicRiskEvaluator.java
│               │   └── RiskAssessment.java
│               ├── routing/
│               │   ├── RoutingEngine.java
│               │   ├── DefaultRoutingEngine.java
│               │   ├── RouteDecision.java
│               │   ├── RuleEvaluation.java
│               │   └── DecisionLogger.java
│               ├── rules/
│               │   ├── RoutingRule.java
│               │   ├── AbstractRoutingRule.java
│               │   ├── BankSupportRule.java
│               │   ├── LowAmountRoutingRule.java
│               │   ├── HighAmountRoutingRule.java
│               │   └── FallbackRule.java
│               └── service/
│
└── test/
    └── java/
        └── com/
            └── paynestsystem/
                ├── domain/
                ├── payment/
                ├── risk/
                │   └── BasicRiskEvaluatorTest.java
                ├── routing/
                │   ├── DefaultRoutingEngineTest.java
                │   ├── RouteDecisionTest.java
                │   └── TestRoutingRule.java
                └── service/
~~~

---

## Design Principles Applied

### Encapsulation

Domain objects protect internal state and validate input.

### Composition

Orders contain and manage OrderItems.

### Abstraction

Payment processing uses PaymentMethod, and routing uses RoutingRule.

### Inheritance

Concrete routing rules extend AbstractRoutingRule.

### Polymorphism

Different payment methods and routing rules are accessed through common interfaces.

### Separation of Concerns

Responsibilities are divided across:

- Domain objects
- Payment processing
- Routing rules
- Routing engine
- Risk evaluation
- Decision logging

### Configurable Policies

Routing preferences and risk thresholds are defined through RoutingConfig.

The current provider-bank configuration supports ProviderA and ProviderB.

Adding additional providers would require extending the provider-bank configuration.

---

## Current Limitations

This project is a capstone implementation intended to demonstrate object-oriented design and policy-driven payment routing.

Current limitations include:

- Risk classification uses transaction amount rather than advanced fraud detection.
- Provider-bank configuration currently supports ProviderA and ProviderB.
- DecisionLogger writes to standard output rather than a persistent audit store.
- Skipped rules are distinguished through audit explanations rather than a dedicated evaluation status.
- Provider selection is simulated through the project provider implementations.

These areas provide opportunities for future development.

---

## Future Improvements

Potential enhancements include:

- Support for additional payment providers
- Generic provider-bank configuration
- Persistent audit logging
- Advanced transaction risk scoring
- Transaction velocity checks
- External configuration loading
- Structured rule evaluation statuses
- More comprehensive integration testing

---

## Author

**Zubaida Khan**

IMI Trainee Java
