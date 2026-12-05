# Expense Tracker Web

A simple web app to record daily expenses and see totals by category and month.
Built with Spring Boot, Thymeleaf and Spring Data JPA. Server-side rendered pages.

> Status: MVP in progress. This is Project 1 of my Spring Boot learning path. A REST API and a Next.js frontend will come later.

## Problem

Tracking expenses in notes or chat is slow and hard to total. This app gives one place to add, edit and delete expenses, and a summary page that shows where the money goes.

## Features

- [ ] Add an expense (amount, category, description, date)
- [ ] List expenses, newest first, with pagination
- [ ] Edit and delete an expense
- [ ] Summary page: total per category and total per month
- [ ] Form validation with clear error messages

Tick each box only when the feature works and has a test.

## Tech stack

| Part | Choice |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot (latest stable) |
| Web / views | Spring Web MVC + Thymeleaf |
| Data | Spring Data JPA (Hibernate) |
| Database | H2 (in-memory) for now. PostgreSQL + Flyway planned |
| Validation | Jakarta Bean Validation |
| Build | Maven |
| Tests | JUnit 5, `@DataJpaTest`, MockMvc |

## Project structure

```
src/main/java/com/hasan082/expense/
  ExpenseTrackerApplication.java
  expense/
    Expense.java              entity
    Category.java             enum
    ExpenseForm.java          form DTO (record) with validation
    ExpenseRepository.java    Spring Data JPA repository
    ExpenseService.java       business rules
    ExpenseController.java    Thymeleaf controller
  summary/
    SummaryService.java       totals per category / month
src/main/resources/
  templates/expense/          list.html, form.html, summary.html
  application.properties
```

## Design decisions

- **Form DTO, not the entity, in the controller.** Prevents over-posting.
- **`BigDecimal` for money** with `precision = 12, scale = 2`. Never `double`.
- **`EnumType.STRING`** for category, so reordering the enum does not break data.
- **Post/Redirect/Get** after saving a form, so a refresh does not submit twice.
- **Thin controller.** Rules live in the service. The service has no web types, so a REST controller can reuse it later.
- **Summary uses a database `GROUP BY` query**, not a loop over all rows.
- **`spring.jpa.open-in-view=false`** to avoid lazy loading in the view layer.

## Run locally

Requirements: JDK 21 or newer, Maven (or the included wrapper).

```bash
git clone https://github.com/hasan082/expense-tracker-web.git
cd expense-tracker-web
./mvnw spring-boot:run
```

Open:

- App: http://localhost:8080/expenses
- H2 console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:expensedb`)

Data is stored in memory and is lost when the app stops.

## Run tests

```bash
./mvnw test
```

## What can go wrong

| Risk | How it is handled / plan |
|---|---|
| Negative or zero amount, empty description, very long text | Bean Validation on the form, errors shown next to the field |
| Double submit (user clicks Save twice) | Post/Redirect/Get; disable the button after click |
| XSS: description contains `<script>` | Use `th:text` (escapes HTML). Never use `th:utext` for user input |
| CSRF on forms | Add Spring Security later; forms will carry a CSRF token |
| Edit or delete an id that does not exist | Return a 404 page |
| Two users edit the same row | Add `@Version` (optimistic locking) later |
| Large table makes the list slow | Pagination now; index on `date` and `category` later |
| H2 data lost on restart | Move to PostgreSQL + Flyway migrations |
| Table name differs from migration name | Use an explicit `@Table(name = "expenses")` |
| N+1 queries when relations are added | Check `show-sql`, use `join fetch` or `@EntityGraph` |

## Roadmap

1. Finish MVP features and tests.
2. Switch to PostgreSQL (Docker) and add Flyway migrations.
3. Add a Dockerfile and GitHub Actions CI.
4. Add REST endpoints (`/api/expenses`) with `ProblemDetail` errors and CORS.
5. Build a Next.js frontend that uses the API.

## Author

Md Hasanuzzaman. GitHub: [hasan082](https://github.com/hasan082)