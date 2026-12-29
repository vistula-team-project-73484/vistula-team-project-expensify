# Expensify

A shared expense splitter for flatmates, trips and group dinners.

**Live app:** https://vistula-team-project-expensify.onrender.com

The free server may take about a minute to wake up.

## Features
- Create, rename and delete groups and members
- Add, edit and delete expenses
- Equal and custom splits
- Balances and settle-up suggestions

## Technology
Java 21, Spring Boot, PostgreSQL (Neon), HTML, JavaScript, Docker, Render

## Architecture
```mermaid
flowchart LR
  Browser[HTML and JavaScript] -->|REST| API[Spring Boot on Render]
  API -->|JPA and JDBC| DB[(PostgreSQL on Neon)]
```

## Setup
1. Run `db/schema.sql` once on an empty PostgreSQL database.
2. Set `DB_URL` (`jdbc:postgresql://HOST/DATABASE?sslmode=require`), `DB_USER` and `DB_PASSWORD`.
3. Run `VistulaTeamProjectExpensifyApplication`.
4. Open `http://localhost:8080`.

Tests: run the classes in `src/test/java` from IntelliJ. The startup test needs the three variables.

## API
| Methods | Path |
|---|---|
| GET, POST | `/api/groups` |
| GET, PUT, DELETE | `/api/groups/{id}` |
| GET, POST | `/api/groups/{groupId}/members` |
| PUT, DELETE | `/api/groups/{groupId}/members/{memberId}` |
| GET, POST | `/api/groups/{groupId}/expenses` |
| PUT, DELETE | `/api/groups/{groupId}/expenses/{id}` |
| GET | `/api/groups/{groupId}/balances` |
| GET | `/api/groups/{groupId}/settlements` |

Example, `POST /api/groups/1/expenses`:
```json
{"description": "Pizza", "amount": 30.00, "paidBy": 1, "memberIds": [1, 2, 3]}
```

## Screenshots
![group.png](doc/group.png)
![groupmem.png](doc/groupmem.png)
![expenese.png](doc/expenese.png)

## Contributions
- Tafadzwa Njela 73176: groups, members and their pages, Website monitoring
- Sean Mashava 73484: expenses, splits, balances, settle-up
- Deployment: Sean Mashava