# Quick Start Guide

## 5-Minute Setup

### 1. Prerequisites Check
```bash
java -version  # Should be 17 or higher
mvn -version   # Should be 3.6 or higher
```

### 2. Build & Run
```bash
# Navigate to project directory
cd equation-solver

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

### 3. Test with cURL

**Store an equation:**
```bash
curl -X POST http://localhost:8080/api/equations/store \
  -H "Content-Type: application/json" \
  -d '{"equation": "3x + 2y - z"}'
```

**Expected Response:**
```json
{
  "message": "Equation stored successfully",
  "equationId": "1"
}
```

**Get all equations:**
```bash
curl -X GET http://localhost:8080/api/equations
```

**Evaluate equation:**
```bash
curl -X POST http://localhost:8080/api/equations/1/evaluate \
  -H "Content-Type: application/json" \
  -d '{"variables": {"x": 2, "y": 3, "z": 1}}'
```

**Expected Response:**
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

## Testing with Postman

1. Import `Postman_Collection.json` into Postman
2. Ensure application is running on `http://localhost:8080`
3. Run requests in order:
   - Store Simple Equation
   - Store Assignment Example Equation
   - Get All Equations
   - Evaluate Assignment Example

## Run Tests

```bash
# Run all tests
mvn test

# Run with coverage report
mvn clean test jacoco:report

# Run specific test class
mvn test -Dtest=ExpressionParserTest
```

## Common Issues

**Port 8080 already in use:**
```bash
# Change port in src/main/resources/application.properties
server.port=8081
```

**Maven build fails:**
```bash
# Clean and rebuild
mvn clean
mvn install -U
```

## Supported Equation Examples

| Equation | Description |
|----------|-------------|
| `x + y` | Simple addition |
| `3x + 2y - z` | With coefficients |
| `x^2 + y^2` | Exponentiation |
| `(x + y) * z` | With parentheses |
| `3.5x + 2.1` | Decimal numbers |
| `-x + y` | Negative terms |

## Next Steps

- Check out the full [README.md](README.md) for detailed documentation
- Explore the test cases in `src/test/java`
- Review API error handling with invalid inputs
- Try complex nested equations like `((x + y) * z) - (a / b)^2`
