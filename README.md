# Smart Quiz Engine

A console quiz application built with **Core Java, Spring Core, Spring JDBC and MySQL**.
Students take timed quizzes and track their progress, and admins manage the question bank.

## Features

**Student**
- Register and log in with email
- Take a timed quiz on a subject (Java, Spring, SQL)
- Three ways to pick questions: Random, Mixed difficulty, Weak topics (based on past attempts)
- See score, attempt history, leaderboard, and topic-wise accuracy

**Admin**
- Add, edit, delete, and list questions
- Input validation (valid difficulty and type, correct answer must match an option)

## Tech Stack

| Area | Technology |
|------|-----------|
| Language | Core Java |
| Framework | Spring Core (IoC, Dependency Injection) |
| Database access | Spring JDBC (`JdbcTemplate`) |
| Database | MySQL 8 |
| Build tool | Maven |
| Tools | IntelliJ IDEA, Git, GitHub |

## Architecture

```mermaid
flowchart TD
    UI["UI: Main, AdminMenu, StudentMenu"] --> S["Service: Student, Question, Quiz, Analytics"]
    S --> ST["Strategy: Scoring, QuestionSelector"]
    S --> D["DAO: JdbcTemplate and SQL"]
    ST --> D
    D --> DB[("MySQL: quiz_db")]
```

Each layer only calls the layer below it.

- **UI**: reads input and prints output. No business logic.
- **Service**: business rules (validation, marking answers, saving attempts).
- **Strategy**: swappable rules, so a new rule means adding one class and changing nothing else.
  - Scoring: `SimpleScoring`, `NegativeMarkingScoring`, `TimeBonusScoring`
  - Question selection: `RandomSelector`, `DifficultyBasedSelector`, `WeakTopicSelector`
- **DAO**: the only place with SQL.
- **Model**: plain data classes that mirror the database tables.

## Project Structure

```
src/main/java/com/gg/quiz/
├── config/      AppConfig (DataSource and JdbcTemplate beans)
├── model/       Question, Student, Attempt, AttemptAnswer, QuizResult, enums
├── dao/         QuestionDao, StudentDao, AttemptDao
├── strategy/    ScoringStrategy, QuestionSelector and their implementations
├── service/     StudentService, QuestionService, QuizService, AnalyticsService
├── exception/   QuestionNotFoundException, StudentNotFoundException
└── ui/          Main, AdminMenu, StudentMenu, Input
```

## Database

Four tables: `questions`, `students`, `attempts`, `attempt_answers`.

```sql
CREATE DATABASE quiz_db;
USE quiz_db;

CREATE TABLE questions (
  id INT PRIMARY KEY AUTO_INCREMENT,
  subject VARCHAR(50),
  difficulty VARCHAR(10),
  type VARCHAR(15),
  question_text VARCHAR(500),
  options VARCHAR(500),
  correct_answer VARCHAR(200)
);

CREATE TABLE students (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100),
  email VARCHAR(100) UNIQUE
);

CREATE TABLE attempts (
  id INT PRIMARY KEY AUTO_INCREMENT,
  student_id INT,
  subject VARCHAR(50),
  score DECIMAL(5,2),
  time_taken_sec INT,
  attempt_date DATETIME,
  FOREIGN KEY (student_id) REFERENCES students(id)
);

CREATE TABLE attempt_answers (
  id INT PRIMARY KEY AUTO_INCREMENT,
  attempt_id INT,
  question_id INT,
  given_answer VARCHAR(200),
  is_correct BOOLEAN,
  FOREIGN KEY (attempt_id) REFERENCES attempts(id),
  FOREIGN KEY (question_id) REFERENCES questions(id)
);
```

Sample questions are added automatically on the first run if the `questions` table is empty.

## Setup

1. Install JDK 17 or newer, MySQL 8, and Maven (or use IntelliJ's built-in Maven).
2. Clone the repo:
   ```
   git clone https://github.com/iamgauravranjan/quiz-engine.git
   ```
3. Create the database by running the SQL above in MySQL Workbench.
4. In `src/main/resources`, copy `application.properties.example` to `application.properties` and put your MySQL password in it.
5. Open the project in IntelliJ, let Maven download the dependencies, and run `com.gg.quiz.ui.Main`.

## Settings (`application.properties`)

| Key | Meaning |
|-----|---------|
| `db.url`, `db.username`, `db.password` | MySQL connection |
| `quiz.timeLimitSec` | Time limit for a quiz, in seconds |
| `quiz.questionCount` | Questions per quiz |
| `quiz.negativeMark` | Penalty per wrong answer (negative marking) |
| `quiz.scoring` | Optional. `simpleScoring`, `negativeMarkingScoring`, or `timeBonusScoring` |

## Concepts Used

- Inversion of Control and Dependency Injection (constructor injection)
- Strategy pattern, DAO pattern, DTO
- Layered architecture
- Spring annotations: `@Configuration`, `@ComponentScan`, `@Component`, `@Service`, `@Repository`, `@Primary`, `@Value`

## Future Improvements

- Web UI with Spring Boot
- Password-based login
- Unit tests for the scoring strategies

## Author

Gaurav Ranjan: [GitHub](https://github.com/iamgauravranjan) | [LinkedIn](https://www.linkedin.com/in/gaurav-ranjan-6b963936a)
