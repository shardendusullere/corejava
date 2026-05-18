# Ecommerce Service

Spring Boot REST microservice for ecommerce products, customers, and orders.

## Endpoints

- `GET /api/products`
- `GET /api/products/{id}`
- `POST /api/products`
- `PUT /api/products/{id}`
- `DELETE /api/products/{id}`
- `GET /api/customers`
- `GET /api/customers/{id}`
- `POST /api/customers`
- `PUT /api/customers/{id}`
- `DELETE /api/customers/{id}`
- `GET /api/orders`
- `GET /api/orders/{id}`
- `POST /api/orders`
- `PATCH /api/orders/{id}/status?status=PAID`

## Example product request

```json
{
  "name": "Smart Watch",
  "description": "Fitness watch with heart-rate tracking",
  "price": 4999.00,
  "stockQuantity": 20
}
```

## Example customer request

```json
{
  "name": "Priya Mehta",
  "email": "priya.mehta@example.com",
  "address": "Mumbai, Maharashtra"
}
```

## Example order request

```json
{
  "customerId": 1,
  "items": [
    {
      "productId": 1,
      "quantity": 1
    },
    {
      "productId": 2,
      "quantity": 2
    }
  ]
}
```

## Run

From the repository root:

```cmd
mvn -pl ecommerce-service spring-boot:run
```

The service runs on port `8085`. H2 console is available at `/h2-console` with JDBC URL `jdbc:h2:mem:ecommercedb`.
