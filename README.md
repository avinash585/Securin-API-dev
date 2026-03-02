# Recipe Management API

A RESTful API built with Spring Boot for managing and searching recipes. This application allows you to upload recipe data in bulk, retrieve paginated recipe lists, and perform advanced searches with multiple filter criteria.

## Features

- **Bulk Recipe Upload**: Upload recipes via JSON file with batch processing for optimal performance
- **Paginated Listing**: Retrieve recipes with pagination and sorting by rating
- **Advanced Search**: Search recipes by title, cuisine, rating, cooking time, and calories
- **Flexible Filtering**: Support for comparison operators (>, <, >=, <=, =) on numeric fields
- **JSON Storage**: Efficiently stores complex data structures (ingredients, instructions, nutrients) as JSON

## Tech Stack

- **Java 17**
- **Spring Boot 4.0.3**
- **Spring Data JPA**
- **MySQL Database**
- **Maven**
- **Lombok**
- **Jackson** for JSON processing

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+

## Database Setup

1. Create a MySQL database:
```sql
CREATE DATABASE recipedb;
```

2. Update database credentials in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/recipedb
spring.datasource.username=your_username
spring.datasource.password=your_password
```

## Installation & Running

1. Clone the repository:
```bash
git clone <repository-url>
cd Recipe
```

2. Build the project:
```bash
mvnw clean install
```

3. Run the application:
```bash
mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### 1. Upload Recipes

Upload recipes from a JSON file.

**Endpoint**: `POST /upload`

**Parameters**: 
- `file` (multipart/form-data): JSON file containing recipe data

**Request Example**:
```bash
curl -X POST http://localhost:8080/upload \
  -F "file=@recipes.json"
```

**Response**:
```json
"Recipes uploaded successfully"
```

### 2. Get All Recipes (Paginated)

Retrieve recipes with pagination and sorting by rating (descending).

**Endpoint**: `GET /api/recipes`

**Query Parameters**:
- `page` (optional, default: 1): Page number
- `limit` (optional, default: 10): Number of recipes per page

**Request Example**:
```bash
curl "http://localhost:8080/api/recipes?page=1&limit=10"
```

**Response**:
```json
{
  "page": 1,
  "limit": 10,
  "total": 10,
  "data": [
    {
      "id": 1,
      "title": "Chicken Curry",
      "cuisine": "Indian",
      "rating": 4.5,
      "prepTime": 15,
      "cookTime": 30,
      "totalTime": 45,
      "description": "Delicious chicken curry",
      "serves": "4",
      "ingredients": "[...]",
      "instructions": "[...]",
      "nutrients": "{...}"
    }
  ]
}
```

### 3. Search Recipes

Search recipes with multiple filter criteria.

**Endpoint**: `GET /api/recipes/search`

**Query Parameters**:
- `title` (optional): Search by recipe title (case-insensitive, partial match)
- `cuisine` (optional): Filter by cuisine type (exact match)
- `rating` (optional): Filter by rating (supports operators: >, <, >=, <=, =)
- `total_time` (optional): Filter by total cooking time in minutes (supports operators)
- `calories` (optional): Filter by calories (supports operators)

**Request Examples**:

Search by title:
```bash
curl "http://localhost:8080/api/recipes/search?title=chicken"
```

Search by multiple criteria:
```bash
curl "http://localhost:8080/api/recipes/search?cuisine=Indian&rating=>=4.0&total_time=<60&calories=<500"
```

**Response**:
```json
[
  {
    "id": 1,
    "title": "Chicken Curry",
    "cuisine": "Indian",
    "rating": 4.5,
    "prepTime": 15,
    "cookTime": 30,
    "totalTime": 45,
    "description": "Delicious chicken curry",
    "serves": "4",
    "ingredients": "...",
    "instructions": "...",
    "nutrients": "..."
  }
]
```

## JSON File Format

The upload endpoint expects a JSON file with the following structure:

```json
{
  "recipe1": {
    "title": "Recipe Name",
    "cuisine": "Cuisine Type",
    "rating": 4.5,
    "prepTime": 15,
    "cookTime": 30,
    "totalTime": 45,
    "description": "Recipe description",
    "serves": "4",
    "ingredients": ["ingredient1", "ingredient2"],
    "instructions": ["step1", "step2"],
    "nutrients": {
      "calories": "350 kcal",
      "protein": "25g",
      "carbs": "30g"
    }
  }
}
```

## Project Structure

```
Recipe/
├── src/
│   ├── main/
│   │   ├── java/com/example/demo/
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── dto/              # Data Transfer Objects
│   │   │   ├── model/            # JPA entities
│   │   │   ├── repository/       # Data access layer
│   │   │   ├── service/          # Business logic
│   │   │   └── RecipeApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── pom.xml
└── README.md
```

## Configuration

Key application properties:

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/recipedb
spring.jpa.hibernate.ddl-auto=update

# File Upload
spring.servlet.multipart.max-file-size=100MB
spring.servlet.multipart.max-request-size=100MB

# Performance
spring.jpa.properties.hibernate.batch_size=50
```

## Performance Optimizations

- Batch processing for bulk uploads (500 recipes per batch)
- Hibernate batch size configuration
- Indexed database queries
- JSON storage for complex nested data

## License

This project is open source and available under the [MIT License](LICENSE).

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.
