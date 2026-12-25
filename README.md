\# Blinkut Flash Sale



A Spring Boot-based flash sale backend designed to manage inventory, product reservations, checkout, payments, and asynchronous inventory synchronization using Apache Kafka.



\## Technology Stack



\- Java 17

\- Spring Boot 3.5.4

\- Spring Web

\- Spring Data JPA / Hibernate

\- MySQL 8

\- Apache Kafka 4.4.0

\- Spring Kafka

\- Maven

\- Docker Compose

\- JUnit 5

\- Spring Boot Actuator

\- Springdoc OpenAPI



\## Core Features



\- Inventory management by store and product.

\- Stock reservation and release.

\- Reservation confirmation and expiry handling.

\- Checkout and order management.

\- Payment processing and order status updates.

\- Product catalog management.

\- Kafka-based inventory event processing.

\- Outbox event publishing.

\- Processed-event tracking for duplicate event handling.

\- Catalog inventory synchronization.



\## Architecture Overview



The application is organized into functional modules:



\- \*\*Inventory:\*\* Manages stock quantities and reservations.

\- \*\*Reservation:\*\* Handles reservation lifecycle and expiry.

\- \*\*Order and Checkout:\*\* Coordinates checkout and order processing.

\- \*\*Payment:\*\* Processes payment results and corresponding order updates.

\- \*\*Catalog:\*\* Maintains product information and synchronized inventory.

\- \*\*Event Processing:\*\* Uses Kafka, an outbox publisher, and processed-event tracking.



\## API Endpoints



| Module | Method | Endpoint |

|---|---|---|

| Inventory | POST | `/api/inventory` |

| Inventory | GET | `/api/inventory/{storeId}/{productId}` |

| Inventory | POST | `/api/inventory/reserve` |

| Reservation | POST | `/api/reservations` |

| Reservation | POST | `/api/reservations/{reservationId}/confirm` |

| Checkout | POST | `/api/checkout` |

| Checkout | GET | `/api/checkout/{orderId}` |

| Payment | POST | `/api/payments` |

| Payment | GET | `/api/payments/{orderId}` |

| Catalog | POST | `/api/catalog` |

| Catalog | GET | `/api/catalog/store/{storeId}` |

| Catalog | GET | `/api/catalog/store/{storeId}/available` |

| Catalog | GET | `/api/catalog/store/{storeId}/product/{productId}` |

| Catalog Sync | POST | `/api/catalog/sync/{storeId}/{productId}` |



\## Prerequisites



\- JDK 17 or later

\- Maven 3.6+

\- MySQL 8

\- Docker Desktop



\## Database Setup



Create the database in MySQL:



```sql

CREATE DATABASE blinkut\_flash\_sale;

```



Configure your database credentials in `src/main/resources/application.properties`.



Default datasource URL:



```properties

spring.datasource.url=jdbc:mysql://localhost:3306/blinkut\_flash\_sale

spring.datasource.username=root

```



Do not commit database passwords or other secrets to GitHub.



\## Start Kafka



Start the Kafka broker using Docker Compose:



```bash

docker compose up -d broker

```



The Kafka broker is exposed at:



```text

localhost:9092

```



The current Docker Compose configuration starts Kafka only. MySQL and the Spring Boot application are configured separately.



\## Run the Application



Using Maven:



```bash

mvn clean spring-boot:run

```



Application base URL:



```text

http://localhost:8080

```



\## Run Tests



```bash

mvn clean test

```



The current test suite includes a Spring Boot application context loading test using JUnit 5.



\## API Documentation



Springdoc OpenAPI dependency is configured in the project.



When the application is running, check:



```text

http://localhost:8080/swagger-ui/index.html

```



\## Actuator



The application includes Spring Boot Actuator.



Base path:



```text

http://localhost:8080/actuator

```



\## Build



Create the executable Spring Boot JAR:



```bash

mvn clean package

```



Generated artifact:



```text

target/blinkut-flash-sale-0.0.1-SNAPSHOT.jar

```



\## CI Pipeline



The project has been built through a Jenkins pipeline that checks out the GitHub repository and executes the Maven build.



The verified Jenkins execution completed with `BUILD SUCCESS` and `Finished: SUCCESS`.



\## Repository



GitHub: https://github.com/Lavkush21/blinkut-flash-sale



\## Note



This project demonstrates backend development concepts including inventory reservation, order processing, event-driven communication, Kafka integration, and asynchronous catalog synchronization.

