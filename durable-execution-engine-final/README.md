# Durable Execution Engine (Final)

## Features
- Durable step execution
- Automatic stack-trace based step IDs
- Zombie step recovery using timeout detection
- SQLite persistence
- Memoization across restarts
- Unit tests for durability

## Build
mvn clean package

## Run
java -jar target/durable-engine-1.0.0.jar

## Run Tests
mvn test