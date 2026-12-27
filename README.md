Tomato Live – Order Dispatch and Live Tracking Backend
Project Overview
Tomato Live is a Java Spring Boot backend for food ordering, automatic rider dispatch, live location tracking, payment webhook processing, and AI-powered customer support.
Technology Stack
- Java
- Spring Boot
- Spring Security
- JWT Authentication
- MySQL
- Spring Data JPA
- REST APIs
- Google Gemini API
- Postman
Main Features
1. User registration and login with JWT authentication.
2. Role-based access for customers, restaurants, riders, and admins.
3. Order creation with idempotency support.
4. Order status management.
5. Rider GPS location updates.
6. Automatic nearest-rider dispatch.
7. Rider offer acceptance and rejection.
8. Offer expiration and retry handling.
9. Customer live order tracking with ETA calculation.
10. Payment webhook signature validation and duplicate-event handling.
11. AI-powered customer support using Gemini.
Running Locally
1. Configure MySQL and create the tomato_live database.
2. Configure the required environment variables:
   - JWT_SECRET
   - GEMINI_API_KEY
   - Database credentials
   - Payment webhook secret
3. Run the application using TomatoLiveApplication.java.
4. The backend runs at http://localhost:8080.
Testing
REST APIs were tested using Postman, including authentication, order creation, dispatch, rider location, tracking, payment webhooks, and AI customer support.
Notes
This project is a backend application.
5. ETA is calculated using distance and an assumed speed, not real-time traffic data.