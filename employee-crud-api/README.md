# Employee CRUD API

Spring Boot REST API for employee CRUD operations.

## Endpoints

- `GET /api/employees`
- `GET /api/employees/{id}`
- `POST /api/employees`
- `PUT /api/employees/{id}`
- `DELETE /api/employees/{id}`

## Example request body

```json
{
  "firstName": "Alice",
  "lastName": "Brown",
  "email": "alice.brown@example.com",
  "department": "Finance"
}
```

## Run

From the repository root:

```cmd
mvn -pl employee-crud-api spring-boot:run
```

Or from the module folder:

```cmd
mvn spring-boot:run
```
