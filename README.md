Official repository of Java Spring Boot: eCommerce Application
(Both Monolithic and Microservices Architecture)

**Developer:** Jashwanth Reddy

Contact Information
- **Email:** [mr.jashwanthreddy@gmail.com](mailto:mr.jashwanthreddy@gmail.com)
- **Mobile:** [+91-8886093806]

# Spring Boot E-Commerce Microservices Application

A comprehensive, production-ready e-commerce platform built using Spring Boot microservices architecture with modern cloud-native patterns and best practices.

## 📋 Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Microservices](#microservices)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Service Details](#service-details)
- [Infrastructure Services](#infrastructure-services)
- [Frontend Application](#frontend-application)
- [Monitoring & Observability](#monitoring--observability)
- [Security](#security)
- [API Documentation](#api-documentation)
- [Development](#development)
- [Testing](#testing)
- [Deployment](#deployment)
- [Contributing](#contributing)

## 🎯 Overview

This project is a full-featured e-commerce platform demonstrating enterprise-grade microservices architecture. It implements industry best practices including service discovery, centralized configuration, API gateway, event-driven communication, caching, circuit breakers, and comprehensive monitoring.

### Key Features

- **Microservices Architecture**: Independently deployable services with clear boundaries
- **Service Discovery**: Netflix Eureka for dynamic service registration and discovery
- **API Gateway**: Centralized routing, authentication, and rate limiting
- **Event-Driven Communication**: Kafka-based asynchronous messaging
- **Distributed Caching**: Redis for high-performance caching
- **Security**: OAuth 2.0 with Keycloak for authentication and authorization
- **Resilience**: Circuit breakers with Resilience4j
- **Centralized Configuration**: Spring Cloud Config Server
- **Monitoring Ready**: Actuator endpoints with Prometheus/Grafana support
- **Modern Frontend**: React-based responsive UI

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Client Browser                          │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                    React Frontend (Port 5000)                   │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│              API Gateway (Port 8080) + OAuth2 + Redis           │
└────────────────────────────┬────────────────────────────────────┘
                             │
        ┌────────────────────┼────────────────────┐
        │                    │                    │
        ▼                    ▼                    ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│   Product    │    │    Order     │    │     User     │
│   Service    │    │   Service    │    │   Service    │
│  (Port 8081) │    │ (Port 8082)  │    │ (Port 8083)  │
│              │    │              │    │              │
│   MongoDB    │    │  PostgreSQL  │    │   MongoDB    │
│   + Redis    │    │   + Kafka    │    │   + Email    │
└──────────────┘    └──────┬───────┘    └──────────────┘
                           │
                           │ Kafka Events
                           │
                           ▼
                  ┌──────────────┐
                  │Notification  │
                  │   Service    │
                  │ (Port 8084)  │
                  │              │
                  │   + Kafka    │
                  │   + Email    │
                  └──────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                    Infrastructure Services                      │
├─────────────────────────────────────────────────────────────────┤
│  Eureka Server (8761) │ Config Server (8888) │ Keycloak (8443) │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                      Supporting Services                        │
├─────────────────────────────────────────────────────────────────┤
│  Kafka (9092) │ Zookeeper (2181) │ RabbitMQ (5672, 15672)      │
│  Redis (6379) │ MongoDB (27017)  │ PostgreSQL (5432)           │
└─────────────────────────────────────────────────────────────────┘
```

## 🔧 Microservices

### Business Services

| Service                  | Port | Database        | Description                                              |
| ------------------------ | ---- | --------------- | -------------------------------------------------------- |
| **Product Service**      | 8081 | MongoDB + Redis | Product catalog management, caching, and search          |
| **Order Service**        | 8082 | PostgreSQL      | Order processing, management, and Kafka event publishing |
| **User Service**         | 8083 | MongoDB         | User management, profiles, and email notifications       |
| **Notification Service** | 8084 | N/A             | Event-driven email notifications via Kafka               |

### Infrastructure Services

| Service            | Port | Description                                                        |
| ------------------ | ---- | ------------------------------------------------------------------ |
| **API Gateway**    | 8080 | Centralized routing, OAuth2 security, rate limiting, Redis session |
| **Eureka Service** | 8761 | Service discovery and registration                                 |
| **Config Service** | 8888 | Centralized configuration management with RabbitMQ refresh         |

### Frontend

| Application        | Port | Technology                    |
| ------------------ | ---- | ----------------------------- |
| **React Frontend** | 5000 | React 19, React Router, Axios |

## 🛠️ Technology Stack

### Backend Technologies

#### Core Framework

- **Spring Boot**: 3.4.4 - 3.5.3
- **Spring Cloud**: 2024.0.1 - 2025.0.0
- **Java**: 17

#### Spring Cloud Components

- **Spring Cloud Gateway**: API Gateway with reactive programming
- **Spring Cloud Config**: Centralized configuration management
- **Netflix Eureka**: Service discovery and registration
- **Spring Cloud Stream**: Event-driven microservices with Kafka
- **Resilience4j**: Circuit breaker and fault tolerance

#### Databases

- **MongoDB**: NoSQL database for Product and User services
- **PostgreSQL 14**: Relational database for Order service
- **Redis 7.2**: Distributed caching and session management

#### Message Brokers

- **Apache Kafka 7.5.0**: Event streaming and asynchronous communication
- **RabbitMQ 4**: Configuration refresh and AMQP messaging
- **Zookeeper 7.5.0**: Kafka cluster coordination

#### Security

- **Keycloak 26.3.2**: OAuth 2.0 / OpenID Connect authentication
- **Spring Security OAuth2**: Resource server implementation
- **JWT**: Token-based authentication

#### Additional Libraries

- **Lombok**: Boilerplate code reduction
- **JaCoCo 0.8.11**: Code coverage reporting
- **Spring Boot Actuator**: Production-ready monitoring endpoints
- **Spring Boot Mail**: Email notification support
- **Jackson**: JSON serialization/deserialization

### Frontend Technologies

- **React**: 19.1.1
- **React Router DOM**: 7.7.1 - Client-side routing
- **Axios**: 1.11.0 - HTTP client
- **React Icons**: 5.5.0 - Icon library
- **Testing Library**: Jest and React Testing Library

### DevOps & Monitoring

- **Docker & Docker Compose**: Containerization
- **Prometheus**: Metrics collection (ready)
- **Grafana**: Metrics visualization (ready)
- **Loki**: Log aggregation (configured)
- **Zipkin**: Distributed tracing (configured)
- **PgAdmin**: PostgreSQL administration
- **RedisInsight**: Redis management UI

## 📦 Prerequisites

Before running this application, ensure you have the following installed:

- **Java Development Kit (JDK)**: 17 or higher
- **Maven**: 3.6+ (for building services)
- **Node.js**: 16+ and npm (for frontend)
- **Docker**: 20.10+ and Docker Compose (for infrastructure)
- **Git**: For cloning the repository

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd mj-ecom-micorservices
```

### 2. Start Infrastructure Services

Navigate to the deployment directory and start all required infrastructure services:

```bash
cd deployment/local
docker-compose up -d
```

This will start:

- PostgreSQL (Port 5432)
- MongoDB (Port 27017)
- Redis (Port 6379)
- Kafka (Port 9092)
- Zookeeper (Port 2181)
- RabbitMQ (Port 5672, Management UI: 15672)
- Keycloak (Port 8443)
- PgAdmin (Port 5050)
- RedisInsight (Port 5540)

### 3. Configure Keycloak

1. Access Keycloak at `http://localhost:8443`
2. Login with credentials: `admin/admin`
3. Import the realm configuration from `keycloak/realm-mj-ecom.json`
4. Configure client credentials and user accounts as needed

### 4. Start Microservices

Start services in the following order:

#### a. Config Service (First)

```bash
cd config-service
mvn clean install
mvn spring-boot:run
```

Wait for the service to start on port 8888.

#### b. Eureka Service (Second)

```bash
cd eureka-service
mvn clean install
mvn spring-boot:run
```

Access Eureka Dashboard at `http://localhost:8761`

#### c. Business Services (Any Order)

**Product Service:**

```bash
cd product-service
mvn clean install
mvn spring-boot:run
```

**Order Service:**

```bash
cd order-service
mvn clean install
mvn spring-boot:run
```

**User Service:**

```bash
cd user-service
mvn clean install
mvn spring-boot:run
```

**Notification Service:**

```bash
cd notification-service
mvn clean install
mvn spring-boot:run
```

#### d. API Gateway (Last)

```bash
cd api-gateway
mvn clean install
mvn spring-boot:run
```

### 5. Start Frontend Application

```bash
cd mj-ecom-frontend
npm install
npm start
```

The frontend will be available at `http://localhost:5000`

### 6. Verify Deployment

- **Eureka Dashboard**: http://localhost:8761 - Check all services are registered
- **API Gateway**: http://localhost:8080 - Main entry point
- **Frontend**: http://localhost:5000 - User interface
- **RabbitMQ Management**: http://localhost:15672 (guest/guest)
- **PgAdmin**: http://localhost:5050
- **RedisInsight**: http://localhost:5540

## 📚 Service Details

### Product Service

**Responsibilities:**

- Product catalog management (CRUD operations)
- Product search and filtering
- Category management
- Product caching with Redis

**Technology:**

- Spring Boot 3.5.3
- MongoDB for data persistence
- Redis for caching
- Resilience4j for circuit breaking
- Eureka client for service discovery

**Key Features:**

- High-performance product queries with Redis caching
- MongoDB for flexible product schema
- Circuit breaker for external service calls
- JaCoCo code coverage reporting

**API Endpoints:**

- `GET /api/products` - List all products
- `GET /api/products/{id}` - Get product by ID
- `POST /api/products` - Create new product
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product

---

### Order Service

**Responsibilities:**

- Order creation and management
- Order status tracking
- Integration with Product and User services
- Publishing order events to Kafka

**Technology:**

- Spring Boot 3.5.3
- PostgreSQL for transactional data
- Kafka for event publishing
- Spring Data JPA
- Resilience4j for fault tolerance

**Key Features:**

- ACID transactions with PostgreSQL
- Event-driven architecture with Kafka
- Circuit breaker for service resilience
- Order lifecycle management

**API Endpoints:**

- `GET /api/orders` - List all orders
- `GET /api/orders/{id}` - Get order by ID
- `POST /api/orders` - Create new order
- `PUT /api/orders/{id}/status` - Update order status
- `GET /api/orders/user/{userId}` - Get orders by user

**Kafka Events Published:**

- `order.created` - When a new order is placed
- `order.updated` - When order status changes
- `order.cancelled` - When an order is cancelled

---

### User Service

**Responsibilities:**

- User registration and profile management
- User authentication support
- Email notifications
- User preferences

**Technology:**

- Spring Boot 3.4.7
- MongoDB for user data
- Spring Mail for email notifications
- Resilience4j for circuit breaking

**Key Features:**

- Flexible user schema with MongoDB
- Email notification integration
- User profile management
- Password management support

**API Endpoints:**

- `GET /api/users` - List all users
- `GET /api/users/{id}` - Get user by ID
- `POST /api/users` - Register new user
- `PUT /api/users/{id}` - Update user profile
- `DELETE /api/users/{id}` - Delete user

---

### Notification Service

**Responsibilities:**

- Consuming order events from Kafka
- Sending email notifications
- Managing notification templates
- Notification history tracking

**Technology:**

- Spring Boot 3.5.3
- Spring Cloud Stream with Kafka
- Spring Mail for email delivery
- Event-driven architecture

**Key Features:**

- Asynchronous event processing
- Email template management
- Kafka consumer for order events
- Reliable notification delivery

**Kafka Events Consumed:**

- `order.created` - Send order confirmation email
- `order.updated` - Send order status update email
- `order.cancelled` - Send cancellation notification

---

### API Gateway

**Responsibilities:**

- Single entry point for all client requests
- Request routing to appropriate microservices
- OAuth 2.0 authentication and authorization
- Rate limiting and throttling
- Session management with Redis
- Cross-cutting concerns (logging, monitoring)

**Technology:**

- Spring Boot 3.4.4
- Spring Cloud Gateway (Reactive)
- Spring Security OAuth2 Resource Server
- Redis for session storage
- Resilience4j for circuit breaking

**Key Features:**

- Reactive, non-blocking architecture
- JWT token validation
- Redis-based session management
- Circuit breaker for downstream services
- CORS configuration
- Request/response filtering

**Routes:**

- `/api/products/**` → Product Service
- `/api/orders/**` → Order Service
- `/api/users/**` → User Service

---

### Config Service

**Responsibilities:**

- Centralized configuration management
- Configuration versioning
- Dynamic configuration refresh
- Environment-specific configurations

**Technology:**

- Spring Boot 3.5.3
- Spring Cloud Config Server
- RabbitMQ for configuration refresh
- Git-based configuration repository

**Key Features:**

- Centralized configuration for all services
- Environment profiles (dev, test, prod)
- Dynamic configuration refresh with Spring Cloud Bus
- Configuration encryption support

**Endpoints:**

- `GET /{application}/{profile}` - Get configuration
- `POST /actuator/busrefresh` - Refresh all configurations

---

### Eureka Service

**Responsibilities:**

- Service registration and discovery
- Health checking of registered services
- Load balancing support
- Service instance metadata management

**Technology:**

- Spring Boot 3.5.3
- Netflix Eureka Server
- Spring Cloud Netflix

**Key Features:**

- Self-preservation mode
- Service health monitoring
- Dashboard for service visualization
- REST API for service queries

**Dashboard:**

- Access at `http://localhost:8761`
- View all registered services
- Monitor service health status

## 🎨 Frontend Application

### Overview

Modern, responsive React-based e-commerce frontend application.

### Features

- **Product Catalog**: Browse and search products
- **Shopping Cart**: Add/remove items, quantity management
- **User Authentication**: Login/register with Keycloak
- **Order Management**: Place orders, view order history
- **Responsive Design**: Mobile-friendly interface
- **Real-time Updates**: Dynamic content updates

### Project Structure

```
mj-ecom-frontend/
├── src/
│   ├── api/              # API integration layer
│   ├── components/       # Reusable React components
│   ├── context/          # React Context for state management
│   ├── pages/            # Page components
│   ├── routes/           # Route configurations
│   ├── App.js            # Main application component
│   └── index.js          # Application entry point
├── public/               # Static assets
└── package.json          # Dependencies and scripts
```

### Available Scripts

- `npm start` - Start development server on port 5000
- `npm build` - Create production build
- `npm test` - Run tests
- `npm run eject` - Eject from Create React App

### Environment Configuration

The frontend connects to the API Gateway at `http://localhost:8080` by default. Update API endpoints in the `src/api/` directory if needed.

## 📊 Monitoring & Observability

### Actuator Endpoints

All services expose Spring Boot Actuator endpoints for monitoring:

- `/actuator/health` - Health check endpoint
- `/actuator/info` - Application information
- `/actuator/metrics` - Application metrics
- `/actuator/prometheus` - Prometheus metrics (when enabled)

### Prometheus & Grafana (Ready)

The project includes configuration for Prometheus and Grafana monitoring:

```bash
cd grafana-prometheus
docker-compose up -d
```

- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3000

### Distributed Tracing (Configured)

Zipkin configuration is available but commented out. To enable:

1. Uncomment Zipkin dependencies in service `pom.xml` files
2. Uncomment Zipkin service in `docker-compose.yml`
3. Start Zipkin: Access at http://localhost:9411

### Logging

Centralized logging with Loki and Grafana Alloy is configured in the `grafana-prometheus/logging` directory.

## 🔐 Security

### Authentication & Authorization

- **Keycloak**: OAuth 2.0 / OpenID Connect provider
- **JWT Tokens**: Stateless authentication
- **API Gateway**: Centralized security enforcement
- **Resource Servers**: Each service validates JWT tokens

### Security Configuration

1. **Keycloak Setup**:
   - Realm: Import from `keycloak/realm-mj-ecom.json`
   - Clients: Configure for frontend and services
   - Users: Create test users with appropriate roles

2. **Service Security**:
   - API Gateway validates all incoming requests
   - Services trust the gateway's authentication
   - Inter-service communication is secured

### Default Credentials

- **Keycloak Admin**: admin/admin
- **RabbitMQ**: guest/guest
- **PostgreSQL**: jashuu/jashuu
- **PgAdmin**: pgadmin4@pgadmin.org/admin

> ⚠️ **Warning**: Change all default credentials in production!

## 📖 API Documentation

### API Gateway Base URL

```
http://localhost:8080
```

### Authentication

All API requests (except public endpoints) require authentication:

```bash
# Get access token from Keycloak
curl -X POST http://localhost:8443/realms/{realm}/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id={client-id}" \
  -d "username={username}" \
  -d "password={password}"

# Use token in requests
curl -X GET http://localhost:8080/api/products \
  -H "Authorization: Bearer {access-token}"
```

### Common Response Codes

- `200 OK` - Successful request
- `201 Created` - Resource created successfully
- `400 Bad Request` - Invalid request data
- `401 Unauthorized` - Missing or invalid authentication
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

## 💻 Development

### Building All Services

```bash
# Build all services
mvn clean install -DskipTests

# Build with tests
mvn clean install
```

### Running Tests

```bash
# Run tests for a specific service
cd {service-name}
mvn test

# Run tests with coverage
mvn clean test jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

### Code Coverage

All services are configured with JaCoCo for code coverage:

- Coverage reports: `target/site/jacoco/index.html`
- Coverage data: `target/jacoco.exec`

### Hot Reload

For development with hot reload:

```bash
# Backend (Spring Boot DevTools)
mvn spring-boot:run

# Frontend (React)
npm start
```

### Database Management

**PostgreSQL (PgAdmin):**

- URL: http://localhost:5050
- Add server: postgres:5432
- Databases: order_db, user_db (auto-created via init script)

**MongoDB:**

- Connection: mongodb://localhost:27017
- Databases: product_db, user_db

**Redis (RedisInsight):**

- URL: http://localhost:5540
- Connection: redis:6379

## 🧪 Testing

### Unit Tests

Each service includes unit tests using JUnit 5 and Mockito:

```bash
cd {service-name}
mvn test
```

### Integration Tests

Integration tests are available for testing service interactions:

```bash
mvn verify
```

### Frontend Tests

```bash
cd mj-ecom-frontend
npm test
```

## 🚢 Deployment

### Docker Deployment

Each service can be containerized:

```bash
# Build Docker image for a service
cd {service-name}
mvn clean package
docker build -t {service-name}:latest .

# Run with Docker Compose
cd deployment/docker
docker-compose up -d
```

### Kubernetes Deployment

Kubernetes manifests are available in the `k8s/` directory (excluded from this README as per requirements).

### Environment Variables

Key environment variables for production:

**Config Service:**

- `SPRING_CLOUD_CONFIG_SERVER_GIT_URI` - Git repository URL
- `SPRING_RABBITMQ_HOST` - RabbitMQ host

**All Services:**

- `SPRING_PROFILES_ACTIVE` - Active profile (dev/test/prod)
- `EUREKA_CLIENT_SERVICE_URL` - Eureka server URL
- `SPRING_CONFIG_IMPORT` - Config server URL

**Database Services:**

- `SPRING_DATASOURCE_URL` - Database connection URL
- `SPRING_DATASOURCE_USERNAME` - Database username
- `SPRING_DATASOURCE_PASSWORD` - Database password

**Kafka:**

- `SPRING_KAFKA_BOOTSTRAP_SERVERS` - Kafka broker addresses

## 🤝 Contributing

### Development Workflow

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Make your changes
4. Run tests: `mvn test`
5. Commit changes: `git commit -am 'Add new feature'`
6. Push to branch: `git push origin feature/your-feature`
7. Submit a pull request

### Code Style

- Follow Java code conventions
- Use Lombok annotations for boilerplate code
- Write meaningful commit messages
- Add unit tests for new features
- Update documentation as needed

### Testing Requirements

- Maintain minimum 70% code coverage
- All tests must pass before merging
- Add integration tests for new endpoints

## 📝 Project Structure

```
mj-ecom-micorservices/
├── api-gateway/              # API Gateway service
├── config-service/           # Configuration server
├── eureka-service/           # Service discovery
├── product-service/          # Product management
├── order-service/            # Order management
├── user-service/             # User management
├── notification-service/     # Notification handling
├── mj-ecom-frontend/         # React frontend
├── deployment/               # Deployment configurations
│   ├── local/               # Local Docker Compose
│   └── docker/              # Docker deployment
├── grafana-prometheus/       # Monitoring configuration
├── keycloak/                # Keycloak realm configuration
└── logs/                    # Application logs
```

## 🔧 Troubleshooting

### Common Issues

**Services not registering with Eureka:**

- Ensure Eureka server is running on port 8761
- Check network connectivity
- Verify `eureka.client.service-url.defaultZone` configuration

**Database connection errors:**

- Verify Docker containers are running: `docker ps`
- Check database credentials in configuration
- Ensure databases are created (init scripts should auto-create)

**Kafka connection issues:**

- Ensure Kafka and Zookeeper are running
- Check `KAFKA_ADVERTISED_LISTENERS` configuration
- Verify topic creation

**Frontend can't connect to backend:**

- Ensure API Gateway is running on port 8080
- Check CORS configuration in API Gateway
- Verify authentication tokens

**Redis connection errors:**

- Ensure Redis container is running
- Check Redis connection configuration
- Verify port 6379 is accessible

### Logs

View logs for specific services:

```bash
# Docker container logs
docker logs {container-name}

# Spring Boot logs
tail -f logs/{service-name}.log

# Follow all logs
docker-compose logs -f
```

## 📞 Support

For issues, questions, or contributions:

- Create an issue in the repository
- Check existing documentation
- Review service-specific README files (if available)

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🙏 Acknowledgments

- Spring Boot and Spring Cloud teams
- Netflix OSS for Eureka
- Apache Kafka community
- Keycloak team
- React community
- All open-source contributors

---

**Built with ❤️ using Spring Boot Microservices Architecture**
