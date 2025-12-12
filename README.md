# Fraud Rules Engine (Spring Boot / H2 / Clean Architecture)

This project implements a high-performance, rules-based transaction screening engine designed to evaluate incoming financial transactions against a defined set of business rules (e.g., velocity, escalating amounts) and flag potential fraud.

## 🚀 Key Features

* **Clean/Hexagonal Architecture:** Strict separation of concerns (Domain, Application, Infrastructure).
* **Persistent Transaction History:** Uses H2 in-memory database with JDBC/Flyway for transactional history storage.
* **Domain-Specific Rules:** Includes `VelocityRule`, `EscalatingAmountRule`, and `BinBlocklistRule`.
* **Dockerized:** Uses a multi-stage `Dockerfile` for easy, secure, and reproducible deployment.
* **Timezone Robustness:** Correctly handles UTC/Offset conversion for accurate velocity checks.

## 🛠️ Prerequisites

* Java 21+ SDK
* Maven 3+
* Docker (Optional, for containerized running)

## 📦 Build and Run Locally

1.  **Clone the Repository:**
    ```bash
    git clone [YOUR_REPO_URL]
    cd fraud-rules-engine
    ```

2.  **Build the Project:**
    This command compiles the source code and packages it into an executable JAR file in the `target/` directory.
    ```bash
    ./mvnw clean package -DskipTests
    ```

3.  **Run the Application:**
    ```bash
    java -jar target/fraud-rules-engine-*.jar
    ```
    The application will start on `http://localhost:8080`.

## 🐳 Running with Docker

Use the provided `Dockerfile` for a single-command build and run experience.

1.  **Build the Docker Image:**
    ```bash
    docker build -t fraud-engine:latest .
    ```

2.  **Run the Container:**
    ```bash
    docker run -d -p 8080:8080 fraud-engine:latest
    ```
    The `-d` flag runs the container in the background. The engine is now accessible on port 8080.

## 🧪 Testing and Validation

The project uses a Spring Boot integration test suite (`@SpringBootTest`) to validate the full stack, including the JDBC persistence and rule logic.

### Running Integration Tests

To run the full suite of tests:

```bash
./mvnw test