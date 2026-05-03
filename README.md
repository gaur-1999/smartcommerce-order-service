# SmartCommerce Order Service

Microservices-based e-commerce backend — Order management service with Kafka event publishing.

## Tech Stack
- Java 17
- Spring Boot 4.x
- Spring Security
- JWT Authentication
- MySQL
- Apache Kafka
- Docker

## Features
- Place Orders with automatic total price calculation
- View your orders
- Cancel PENDING orders
- Kafka event publishing on order placement
- Only owner can view/cancel their orders
- Global Exception Handling

## API Endpoints

| Method | URL | Description | Auth |
|--------|-----|-------------|------|
| POST | /api/orders | Place new order | Yes |
| GET | /api/orders | Get my orders | Yes |
| GET | /api/orders/{id} | Get order by ID | Yes |
| PUT | /api/orders/{id}/cancel | Cancel order | Yes |
## Kafka Integration
- **Topic:** order-placed-topic
- **Event:** OrderPlacedEvent published on every new order
- **Consumer:** Notification Service listens and sends alerts

## Setup

1. Clone the repo
2. Create MySQL database: `smartcommerce_orders`
3. Start Kafka using docker-compose
4. Copy `application.properties.example` to `application.properties`
5. Add your MySQL password
6. Run the application — Port 8083

## Related Services
- [User Service](https://github.com/gaur-1999/smartcommerce-user-service)
- [Product Service](https://github.com/gaur-1999/smartcommerce-product-service)
- [Notification Service](https://github.com/gaur-1999/smartcommerce-notification-service)
