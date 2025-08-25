# Song Library
Java application for managing songs, authors and albums.
Sort of study project.

## Features
- Manage **Songs**, **Authors**, and **Albums**
- Create, search and filter entities

## Running
```bash
git clone <repo-url>
./gradlew build
./gradlew bootRun --args='--spring.profiles.active=h2'
```

## Project Structure
- app/ - Spring Boot Main module
- controller/ - REST controllers
- dao/ - JPA repositories
- dto/ - Data Transfer Objects
- entity/ - Database entities
- service/ - Business logic
- validation/ - Custom validators