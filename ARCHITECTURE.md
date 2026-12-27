# Tomato Live – System Architecture

## 1. Overview

Tomato Live is a Spring Boot backend that manages food orders, rider dispatch, GPS location updates, customer tracking, payment webhooks, and AI-powered customer support.

## 2. Technology Stack

- Java 17
- Spring Boot
- Spring Security and JWT
- MySQL
- Spring Data JPA
- REST APIs
- Google Gemini API
- Postman

## 3. Main Components

### Authentication and Authorization
- Users register and log in.
- JWT tokens authenticate API requests.
- Role-based access is provided for CUSTOMER, RESTAURANT, RIDER, and ADMIN.

### Order Management
- Customers create orders.
- Idempotency keys prevent duplicate order creation.
- Order status is managed through the order lifecycle.

### Rider Location
- Riders update their GPS coordinates.
- Rider locations and update timestamps are stored in MySQL.
- Online riders are identified using recent location updates.

### Automatic Dispatch
- New orders enter a dispatch queue.
- The dispatch worker searches for the nearest available online rider.
- Riders can accept or reject offers.
- Offers expire after 30 seconds.
- Expired or rejected offers can be retried.

### Live Tracking and ETA
- Customers can track their own orders.
- Tracking returns order status, dispatch status, rider location, and ETA.
- ETA is estimated using straight-line distance and an assumed speed of 20 km/hour.
- Live road traffic is not currently included.

### Payment Webhooks
- Payment webhook signatures are validated.
- Payment status is updated for the corresponding order.
- Duplicate webhook events are ignored.

### AI Customer Support
- Google Gemini generates responses to customer questions.
- Customer order details are retrieved from the database.
- Customers cannot access another customer's order information through this service.

## 4. Request Flow

1. Customer logs in and receives a JWT.
2. Customer creates an order.
3. The order enters the dispatch queue.
4. The dispatch worker searches for an online rider.
5. The rider receives an offer and accepts or rejects it.
6. The customer tracks the order and views the estimated delivery time.
7. Payment webhook events update payment status.
8. Customer support answers order-related questions using Gemini.

## 5. Dispatch Processing

The dispatch queue uses an in-memory BlockingQueue.

Scheduled workers process queued orders, retry pending orders, and expire offers.

Order updates use database locking and optimistic versioning to help prevent conflicting updates.

## 6. Limitations and Future Improvements

- Integrate a road-routing and live traffic API for more accurate ETA.
- Use a persistent message broker for dispatch queue durability.
- Improve rider availability and location queries for larger workloads.
- Add production monitoring, logging, and deployment configuration.
- Expand automated integration and concurrent-load testing.

## 7. Testing

APIs were tested using Postman. A separate in-memory simulator tested nearest-rider matching with 100 riders and 200 orders. This simulator is a matching benchmark, not a full database-backed concurrent dispatch load test.