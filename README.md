## Recipe Data Collection (Spring Boot + MySQL + React)

### Backend (recipe-api)

- Java 17, Spring Boot 3, Spring Web, Spring Data JPA, MySQL, Lombok, Jackson
- JSON stored in MySQL using `hibernate-types` JSON mapping

#### Run

1. Start MySQL locally and create DB `recipesdb` (user `root`/`root` or edit `application.properties`).
2. From project root:
   - Build/run: `mvn spring-boot:run`
3. On first run, the app loads `src/main/resources/recipes.json` and inserts into `recipes`.

#### API

- GET `/api/recipes?page=1&limit=10`
- GET `/api/recipes/search?title=pie&rating=>=4.5&total_time<=60&cuisine=Italian&calories<=400`

Notes:

- Invalid numbers like `NaN` are stored as `null`.
- Default sort is by rating DESC.

### Frontend (recipe-ui)

Vite + React + MUI + Axios.

#### Run

1. `cd recipe-ui`
2. `npm i`
3. `npm run dev` (proxies `/api` to `http://localhost:8080`)

#### Features

- Paginated table with title, cuisine, rating, total time, serves
- Filters: title, cuisine, rating (>=4.5 etc), total time (<=60 etc)
- Row click opens drawer with description, times, and nutrients

### Example Postman Tests

- `GET http://localhost:8080/api/recipes?page=1&limit=10`
- `GET http://localhost:8080/api/recipes/search?title=pie&rating=>=4.5`
