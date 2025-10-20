# Inventory Management System - Spring Boot API

A comprehensive RESTful API for managing items, inventory, and orders with automatic stock tracking and validation.

## Features

- ✅ **H2 Database** - In-memory database for easy setup
- ✅ **Proper Table Relations** - Foreign keys and entity relationships
- ✅ **Mandatory Fields Validation** - Jakarta validation annotations
- ✅ **Exception Handling** - Global exception handler with proper error responses
- ✅ **Stock Management Logic** - Automatic stock calculation and validation
- ✅ **Unit Tests** - JUnit tests for critical business logic
- ✅ **Postman Collection** - Ready-to-use API testing collection
- ✅ **Pagination & Sorting** - For all listing endpoints

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- H2 Database
- Lombok
- JUnit 5
- Maven

## Project Structure

```
src/main/java/com/inventory/
├── entity/          # Entity classes (Item, Inventory, Order)
├── repository/      # JPA repositories
├── service/         # Business logic layer
├── controller/      # REST API endpoints
└── exception/       # Custom exceptions and global handler

src/test/java/com/inventory/
└── service/         # Unit tests
```

## Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Postman (for API testing)

### Installation & Running

1. **Clone or create the project structure** with all the provided files

2. **Build the project:**
```bash
mvn clean install
```

3. **Run the application:**
```bash
mvn spring-boot:run
```

4. **Access H2 Console:**
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:inventorydb`
- Username: `sa`
- Password: (leave empty)

## API Endpoints

### Base URL: `http://localhost:8080`

### 1. ITEM APIs

#### Get Item by ID (with remaining stock)
```http
GET /api/items/{id}
```

#### List All Items (Paginated)
```http
GET /api/items?page=0&size=10&sortBy=id&sortDir=ASC
```

#### Create Item
```http
POST /api/items
Content-Type: application/json

{
  "name": "Pen",
  "price": 5
}
```

#### Update Item
```http
PUT /api/items/{id}
Content-Type: application/json

{
  "name": "Premium Pen",
  "price": 7
}
```

#### Delete Item
```http
DELETE /api/items/{id}
```

### 2. INVENTORY APIs

#### Get Inventory by ID
```http
GET /api/inventory/{id}
```

#### List All Inventory (Paginated)
```http
GET /api/inventory?page=0&size=10&sortBy=id&sortDir=ASC
```

#### Create Inventory - Top Up
```http
POST /api/inventory
Content-Type: application/json

{
  "item": {
    "id": 1
  },
  "qty": 10,
  "type": "T"
}
```

#### Create Inventory - Withdrawal
```http
POST /api/inventory
Content-Type: application/json

{
  "item": {
    "id": 1
  },
  "qty": 2,
  "type": "W"
}
```

#### Update Inventory
```http
PUT /api/inventory/{id}
Content-Type: application/json

{
  "item": {
    "id": 1
  },
  "qty": 5,
  "type": "T"
}
```

#### Delete Inventory
```http
DELETE /api/inventory/{id}
```

### 3. ORDER APIs

#### Get Order by ID
```http
GET /api/orders/{id}
```

#### List All Orders (Paginated)
```http
GET /api/orders?page=0&size=10&sortBy=id&sortDir=ASC
```

#### Create Order
```http
POST /api/orders
Content-Type: application/json

{
  "orderNo": "O1",
  "item": {
    "id": 1
  },
  "qty": 2
}
```
**Note:** When an order is created, it automatically creates a withdrawal inventory transaction and validates stock availability.

#### Update Order
```http
PUT /api/orders/{id}
Content-Type: application/json

{
  "orderNo": "O1",
  "item": {
    "id": 1
  },
  "qty": 3
}
```

#### Delete Order
```http
DELETE /api/orders/{id}
```

## Business Logic

### Stock Management

1. **Top Up (T):** Increases stock
2. **Withdrawal (W):** Decreases stock
3. **Order Creation:** Automatically creates a withdrawal transaction

### Stock Calculation Formula
```
Remaining Stock = SUM(T quantities) - SUM(W quantities)
```

### Validation Rules

1. **Item Creation:**
   - Name is required (not blank)
   - Price is required and must be >= 0

2. **Inventory Operations:**
   - Item ID must exist
   - Quantity must be >= 1
   - Type must be T or W
   - Withdrawal cannot exceed available stock

3. **Order Creation:**
   - Order number must be unique
   - Item ID must exist
   - Quantity must be >= 1
   - Stock must be sufficient for the order
   - Price is auto-calculated: `item.price * quantity`

## Error Responses

### Insufficient Stock
```json
{
  "status": 400,
  "message": "Insufficient stock for item: Pen. Available: 3, Requested: 5",
  "timestamp": "2025-10-20T10:30:00"
}
```

### Resource Not Found
```json
{
  "status": 404,
  "message": "Item not found with id: 999",
  "timestamp": "2025-10-20T10:30:00"
}
```

### Duplicate Order Number
```json
{
  "status": 409,
  "message": "Order number already exists: O1",
  "timestamp": "2025-10-20T10:30:00"
}
```

### Validation Error
```json
{
  "name": "Item name is required",
  "price": "Price must be greater than or equal to 0"
}
```

## Testing

### Run Unit Tests
```bash
mvn test
```

### Test Coverage
- ItemServiceTest: Tests CRUD operations and stock calculation
- OrderServiceTest: Tests order creation with stock validation

### Manual Testing with Postman

1. **Import the Postman Collection:**
   - Open Postman
   - Click Import
   - Select the `Inventory_Management_API.postman_collection.json` file

2. **Test Flow Example:**
   ```
   1. Create Item (Pen, price: 5)
   2. Create Inventory Top Up (qty: 10, type: T)
   3. Get Item → should show remainingStock: 10
   4. Create Order (qty: 2) → auto creates withdrawal
   5. Get Item → should show remainingStock: 8
   6. Try Create Order (qty: 20) → should fail with insufficient stock error
   ```

## Sample Data Setup

Execute these requests in order to set up sample data:

```bash
# 1. Create Items
POST /api/items - {"name": "Pen", "price": 5}
POST /api/items - {"name": "Book", "price": 10}
POST /api/items - {"name": "Bag", "price": 30}

# 2. Top Up Inventory
POST /api/inventory - {"item": {"id": 1}, "qty": 5, "type": "T"}
POST /api/inventory - {"item": {"id": 2}, "qty": 10, "type": "T"}
POST /api/inventory - {"item": {"id": 3}, "qty": 30, "type": "T"}

# 3. Create Orders
POST /api/orders - {"orderNo": "O1", "item": {"id": 1}, "qty": 2}
POST /api/orders - {"orderNo": "O2", "item": {"id": 2}, "qty": 3}
```

## Database Schema

### ITEM Table
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| name | VARCHAR | NOT NULL |
| price | DOUBLE | NOT NULL |

### INVENTORY Table
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| item_id | BIGINT | FOREIGN KEY → item(id), NOT NULL |
| qty | INTEGER | NOT NULL |
| type | VARCHAR | NOT NULL (T or W) |

### ORDERS Table
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| order_no | VARCHAR | NOT NULL, UNIQUE |
| item_id | BIGINT | FOREIGN KEY → item(id), NOT NULL |
| qty | INTEGER | NOT NULL |
| price | DOUBLE | NOT NULL |

## Key Features Explained

### 1. Remaining Stock Display
When getting an item, the API calculates and displays the remaining stock based on all inventory transactions:
```java
remainingStock = inventoryRepository.calculateRemainingStock(itemId);
```

### 2. Automatic Stock Deduction
When creating an order, the system:
- Validates stock availability
- Creates the order
- Automatically creates a withdrawal inventory transaction

### 3. Stock Validation on Withdrawal
Prevents negative stock by checking before allowing withdrawals:
```java
if (currentStock < withdrawalQty) {
    throw new InsufficientStockException(...);
}
```

## Development Notes

- **H2 Console** is enabled for easy database inspection
- **SQL logging** is enabled to see generated queries
- All entities use **Lombok** for cleaner code
- **Transactional** annotations ensure data consistency
- **Global exception handler** provides consistent error responses

## Contributing

To add new features:
1. Create entity in `entity` package
2. Create repository interface extending `JpaRepository`
3. Implement business logic in `service` package
4. Create REST endpoints in `controller` package
5. Add exception handling in `GlobalExceptionHandler`
6. Write unit tests in `test` package

## License

This project is created for educational purposes.

## Support

For issues or questions, please check:
- H2 Console: http://localhost:8080/h2-console
- API Documentation: Use Postman collection
- Logs: Check console output for SQL queries and errors
