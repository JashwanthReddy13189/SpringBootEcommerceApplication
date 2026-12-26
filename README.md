![Spring Boot Commerce — Java   /   Spring Boot   /   Kafka](docs/banner.svg)

<p align="center">
  <a href="#how-it-works">How it works</a> &nbsp; · &nbsp; <a href="#run-locally"><strong>Run locally</strong></a> &nbsp; · &nbsp; <a href="#try-it">Try it</a> &nbsp; · &nbsp; <a href="https://github.com/mrjashwanthreddy">Developer profile ↗</a>
</p>

What changes when checkout moves out of a single application? This repository implements **two versions of an online store**. Follow the order flow in each to compare shared persistence with service boundaries.

## How it works

| | [Monolith](mj-ecom) | [Microservices](mj-ecom-micorservices) |
| --- | --- | --- |
| Entry point | One Spring Boot application | [API gateway](mj-ecom-micorservices/api-gateway) |
| Checkout | [OrderServiceImpl](mj-ecom/src/main/java/com/ecommerce/project/service/impl/OrderServiceImpl.java) coordinates the payment, order, stock and cart | [Order controller](mj-ecom-micorservices/order-service/src/main/java/mj/ecom/orderservice/controller/OrderController.java) delegates to a dedicated order service |
| Local data | MySQL | [Infrastructure stack](mj-ecom-micorservices/deployment/local/docker-compose.yml) includes PostgreSQL, MongoDB and Redis |
| Browser client | [Storefront](mj-frontend/mj-ecom-frontend) | [Service-based storefront](mj-ecom-micorservices/mj-ecom-frontend) |

```mermaid
flowchart TD
  A["Storefront"] --> B["API gateway"]
  B --> C["Product service"]
  B --> D["Order service"]
  B --> E["User service"]
```

## Run locally

**Start with the monolith.** Use JDK 17, Maven and a local MySQL database named `mjEcommerce`. Give a dedicated development account access to this database. Set `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` and `SPRING_APP_JWTSECRET` in your environment with local development values.

```powershell
Set-Location mj-ecom
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3306/mjEcommerce"
mvn spring-boot:run
```

Check the startup log for port **5000**. Hibernate is configured to update the schema. If startup fails, check the database name, permissions and port before starting a frontend.

**Explore the distributed version separately.** From the repository root, inspect the available Docker Compose services without starting them.

```powershell
docker compose -f mj-ecom-micorservices/deployment/local/docker-compose.yml config --services
```

The [service guide](mj-ecom-micorservices/README.md) covers the larger setup. Review [configuration](mj-ecom-micorservices/config-service), [discovery](mj-ecom-micorservices/eureka-service) and [identity](mj-ecom-micorservices/keycloak) before bringing up the domain services. The local infrastructure file alone does not start the entire store.

## Try it

Trace **one checkout** in the two linked source files above.

1. In the monolith, locate where the order is saved, stock is updated and items leave the cart.
2. In the order microservice, follow `POST /api/orders`. The controller reads `X-User-ID` and returns **201** when creation succeeds or **400** when the service returns an empty result.
3. Compare that path with `GET /api/orders`, which lists orders for the supplied user ID. These are service-level routes. Use the configured gateway and authentication flow for end-user requests.

**Design question** · If a client retries checkout after losing the response, where would you prevent a second order?

---

**[Jashwanth Reddy Karumudi](https://github.com/mrjashwanthreddy)** &nbsp; · &nbsp; [LinkedIn](https://www.linkedin.com/in/jashwanth-java-developer/) &nbsp; · &nbsp; Next project → [Real-time Chat](https://github.com/mrjashwanthreddy/realtime-chat)
