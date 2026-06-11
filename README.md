# Order Servlet CRUD API

Java web application created for homework 37.1: working with Servlet API.

The application implements CRUD operations for orders and products using Java Servlet API, Apache Tomcat, Jackson, JUnit 5 and Mockito.

## Stack

- Java 17
- Maven
- Apache Tomcat 
- Jakarta Servlet API
- Jackson
- JUnit 5
- Mockito

## Entities

### Product

Product contains:

- id
- name
- cost

### Order

Order contains:

* id
* date
* cost
* products

## API Endpoints

| Method | URL            | Description        |
| ------ | -------------- | ------------------ |
| POST   | `/orders`      | Create order       |
| GET    | `/orders?id=1` | Get order by id    |
| PUT    | `/orders?id=1` | Update order by id |
| DELETE | `/orders?id=1` | Delete order by id |

## Example JSON

```json
{
  "products": [
    {
      "id": 1,
      "name": "Phone",
      "cost": 1000
    },
    {
      "id": 2,
      "name": "Case",
      "cost": 50
    }
  ]
}
```

## Build Project

```bash
mvn clean package
```

## Run Tests

```bash
mvn test
```

## Deploy

After build, copy the generated WAR file to Tomcat `webapps` directory:

```bash
cp target/orders-api.war ~/tomcat/webapps/
```

Application URL:

```text
http://localhost:8080/orders-api/orders
```

## Author

Morphes
