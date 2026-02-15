# Equation Solver - Spring Boot Application

A RESTful Spring Boot application for storing and evaluating algebraic equations using postfix expression trees.

## 🎯 Features

- **Store Equations**: Parse and save algebraic equations in a postfix tree structure
- **Retrieve Equations**: Get all stored equations reconstructed from postfix trees
- **Evaluate Equations**: Calculate results by substituting variable values using the postfix tree
- **Robust Error Handling**: Comprehensive validation and error messages
- **In-Memory Storage**: Fast, thread-safe storage using ConcurrentHashMap

## 🏗️ Architecture

### Design Patterns Used

1. **Layered Architecture**: Clean separation of concerns (Controller → Service → Repository)
2. **Repository Pattern**: Abstraction of data access logic
3. **DTO Pattern**: Separate data transfer objects for API communication
4. **Strategy Pattern**: Expression parsing and tree traversal strategies
5. **Builder Pattern**: Using Lombok for object construction

### Project Structure

```
src/
├── main/
│   ├── java/com/equation/solver/
│   │   ├── controller/         # REST API endpoints
│   │   ├── service/            # Business logic
│   │   ├── repository/         # Data access layer
│   │   ├── model/              # Domain models
│   │   ├── dto/                # Data transfer objects
│   │   ├── exception/          # Custom exceptions and handlers
│   │   └── util/               # Utility classes (parser, traversal)
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/equation/solver/  # Unit and integration tests
```

## 🚀 Getting Started

### Prerequisites

- **Java 17** or higher
- **Maven 3.6+**
- **Git**

### Installation & Running

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd equation-solver
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

   Or run the JAR file:
   ```bash
   java -jar target/equation-solver-1.0.0.jar
   ```

4. **Access the application**
   - Base URL: `http://localhost:8080`
   - API Endpoints: `http://localhost:8080/api/equations`

## 📡 API Endpoints

### 1. Store an Equation

**Endpoint:** `POST /api/equations/store`

**Request Body:**
```json
{
  "equation": "3x + 2y - z"
}
```

**Response:** `201 Created`
```json
{
  "message": "Equation stored successfully",
  "equationId": "1"
}
```

**Example using cURL:**
```bash
curl -X POST http://localhost:8080/api/equations/store \
  -H "Content-Type: application/json" \
  -d '{"equation": "3x + 2y - z"}'
```

---

### 2. Retrieve All Equations

**Endpoint:** `GET /api/equations`

**Response:** `200 OK`
```json
{
  "equations": [
    {
      "equationId": "1",
      "equation": "3 * x + 2 * y - z"
    },
    {
      "equationId": "2",
      "equation": "x ^ 2 + y ^ 2 - 4"
    }
  ]
}
```

**Example using cURL:**
```bash
curl -X GET http://localhost:8080/api/equations
```

---

### 3. Evaluate an Equation

**Endpoint:** `POST /api/equations/{equationId}/evaluate`

**Request Body:**
```json
{
  "variables": {
    "x": 2,
    "y": 3,
    "z": 1
  }
}
```

**Response:** `200 OK`
```json
{
  "equationId": "1",
  "equation": "3 * x + 2 * y - z",
  "variables": {
    "x": 2.0,
    "y": 3.0,
    "z": 1.0
  },
  "result": 11.0
}
```

**Example using cURL:**
```bash
curl -X POST http://localhost:8080/api/equations/1/evaluate \
  -H "Content-Type: application/json" \
  -d '{"variables": {"x": 2, "y": 3, "z": 1}}'
```

## 🧪 Testing

### Run All Tests

```bash
mvn test
```

### Run Specific Test Class

```bash
mvn test -Dtest=ExpressionParserTest
```

### Test Coverage

The project includes comprehensive tests:
- **Unit Tests**: Testing individual components (Parser, Traversal, Service)
- **Integration Tests**: Testing REST API endpoints with MockMvc
- **Edge Cases**: Invalid equations, missing variables, division by zero, etc.

### Example Test Scenarios

✅ Simple equations: `x + y`, `3x - 2y`  
✅ Complex equations: `3x + 2y - z`, `x^2 + y^2 - 4`  
✅ Parentheses: `(x + y) * z`  
✅ Implicit multiplication: `3x`, `2(x+1)`  
✅ Decimal numbers: `3.5x + 2.1`  
✅ Negative numbers: `-x + y`  
✅ Operator precedence: `x + y * z`  
✅ Error cases: Empty equations, mismatched parentheses, missing variables

## 📝 Postman Collection

### Import Collection

1. Open Postman
2. Click **Import** → **Raw Text**
3. Paste the following JSON:

```json
{
  "info": {
    "name": "Equation Solver API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Store Equation",
      "request": {
        "method": "POST",
        "header": [{"key": "Content-Type", "value": "application/json"}],
        "body": {
          "mode": "raw",
          "raw": "{\"equation\": \"3x + 2y - z\"}"
        },
        "url": "http://localhost:8080/api/equations/store"
      }
    },
    {
      "name": "Get All Equations",
      "request": {
        "method": "GET",
        "url": "http://localhost:8080/api/equations"
      }
    },
    {
      "name": "Evaluate Equation",
      "request": {
        "method": "POST",
        "header": [{"key": "Content-Type", "value": "application/json"}],
        "body": {
          "mode": "raw",
          "raw": "{\"variables\": {\"x\": 2, \"y\": 3, \"z\": 1}}"
        },
        "url": "http://localhost:8080/api/equations/1/evaluate"
      }
    }
  ]
}
```

### Test Workflow in Postman

1. **Store an equation**: Send POST to `/api/equations/store`
2. **Get all equations**: Send GET to `/api/equations`
3. **Evaluate equation**: Send POST to `/api/equations/1/evaluate`

## 🔍 Technical Implementation Details

### Expression Parsing

The application uses the **Shunting Yard Algorithm** to convert infix notation to postfix:

1. **Tokenization**: Break equation into tokens (numbers, variables, operators)
2. **Validation**: Check for syntax errors and balanced parentheses
3. **Infix to Postfix**: Convert using operator precedence rules
4. **Tree Construction**: Build expression tree from postfix notation

### Supported Operations

| Operator | Description | Precedence | Example |
|----------|-------------|------------|---------|
| `+` | Addition | 1 | `x + y` |
| `-` | Subtraction | 1 | `x - y` |
| `*` | Multiplication | 2 | `3 * x` |
| `/` | Division | 2 | `x / 2` |
| `^` | Exponentiation | 3 | `x ^ 2` |

### Expression Tree Structure

```
Example: 3x + 2y - z

Tree Structure:
        -
       / \
      +   z
     / \
    *   *
   / \ / \
  3  x 2  y
```

## ⚠️ Error Handling

The application provides detailed error messages for:

- **Invalid Equation Syntax**: Consecutive operators, mismatched parentheses
- **Missing Variables**: When evaluation lacks required variable values
- **Division by Zero**: Prevents mathematical errors
- **Unknown Operators**: Validates supported operations
- **Not Found**: When equation ID doesn't exist

**Example Error Response:**
```json
{
  "status": 400,
  "message": "Missing value for variable: x",
  "timestamp": "2025-02-15T10:30:00"
}
```

## 🛠️ Technology Stack

- **Java 17**: Programming language
- **Spring Boot 3.2.0**: Application framework
- **Spring Web**: REST API support
- **Spring Validation**: Request validation
- **Lombok**: Reduce boilerplate code
- **JUnit 5**: Unit testing
- **MockMvc**: Integration testing
- **Maven**: Build tool

## 📊 Code Quality

- ✅ **Clean Code**: Following SOLID principles
- ✅ **Separation of Concerns**: Clear layer boundaries
- ✅ **Exception Handling**: Global exception handler
- ✅ **Logging**: SLF4J with appropriate log levels
- ✅ **Thread Safety**: ConcurrentHashMap for in-memory storage
- ✅ **Validation**: Input validation with Jakarta Validation
- ✅ **Test Coverage**: Comprehensive unit and integration tests

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is created as part of a backend assignment.

## 👨‍💻 Author

Developed with ❤️ as a backend assignment solution

---

## 📞 Support

For issues or questions, please create an issue in the repository.
